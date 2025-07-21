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
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Group;
import com.chatsdk.database.model.SpecialChat;

import java.util.List;

public class SpecialChatAdapter extends BaseAdapter {
    private Context context;
    private List<SpecialChat> data;
    private LayoutInflater inflater;

    public SpecialChatAdapter(Context ctx, List<SpecialChat> data) {
        context = ctx;
        this.data = data;
        inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    public void setSpecialChats(List<SpecialChat> data) {
        this.data = data;
        notifyDataSetChanged();
    }

    public int getCount() {
        return data.size();
    }

    public Object getItem(int position) {
        return data.get(position);
    }

    public long getItemId(int position) {
        return position;
    }

    @Override
    public int getViewTypeCount() {
        return 1;
    }

    @SuppressLint("ViewHolder")
    public View getView(final int position, View convertView, ViewGroup parent) {
        ConversationHolder holder;
        final SpecialChat specialChat = data.get(position);
        holder = new ConversationHolder();
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.azstack_row_favorite_conversations, null);
            holder.tvName = (TextView) convertView.findViewById(R.id.tv_name);
            holder.tvCountMsg = (TextView) convertView.findViewById(R.id.tvCountMsg);
            holder.tvCountRequest = (TextView) convertView.findViewById(R.id.tvCountRequest);
            holder.imvAvatar = (ImageView) convertView.findViewById(R.id.im_avatar);
            holder.imvStatus = (ImageView) convertView.findViewById(R.id.imvStatus);
            holder.tvTitle = (TextView) convertView.findViewById(R.id.tv_title);
            holder.iconChannel = (TextView) convertView.findViewById(R.id.tv_icon_channel);
            holder.vContent = convertView.findViewById(R.id.v_content);
            holder.vTitle = convertView.findViewById(R.id.v_title);
            holder.vDilivery = convertView.findViewById(R.id.v_dilivery);
            holder.imAdd = (ImageView) convertView.findViewById(R.id.im_add_new);
            convertView.setTag(holder);
        } else {
            holder = (ConversationHolder) convertView.getTag();
        }
        holder.vTitle.setVisibility(View.GONE);
        holder.vContent.setVisibility(View.VISIBLE);
        holder.imAdd.setVisibility(View.GONE);
        holder.vDilivery.setVisibility(View.VISIBLE);
        String name = "";
        switch (specialChat.type) {
            case SpecialChat.SPECIAL_TYPE_TITLE: {
                holder.vTitle.setVisibility(View.VISIBLE);
                holder.vContent.setVisibility(View.GONE);
                holder.vDilivery.setVisibility(View.GONE);
                holder.tvCountMsg.setVisibility(View.GONE);
                holder.imvStatus.setVisibility(convertView.GONE);
                if (specialChat.typeTitle == SpecialChat.SPECIAL_TYPE_FAVORITE_CHAT || specialChat.typeTitle == SpecialChat.SPECIAL_TYPE_LIVE_SUPPORT) {
                    holder.imAdd.setVisibility(View.GONE);
                } else {
                    holder.imAdd.setVisibility(View.VISIBLE);
                }

                if (specialChat.typeTitle == SpecialChat.SPECIAL_TYPE_LIVE_SUPPORT ) {
                    holder.tvCountRequest.setVisibility(View.VISIBLE);
                    holder.tvCountRequest.setText(specialChat.countRequest + "");

                } else {
                    holder.tvCountRequest.setVisibility(View.GONE);
                }
                holder.tvTitle.setText(specialChat.title);
            }
            break;
            case SpecialChat.SPECIAL_TYPE_BROADCAST: {
                holder.tvCountRequest.setVisibility(View.GONE);
                holder.tvCountMsg.setVisibility(View.GONE);
                holder.imvStatus.setVisibility(convertView.GONE);
                holder.imvAvatar.setVisibility(convertView.VISIBLE);
                holder.iconChannel.setVisibility(convertView.GONE);
                name = specialChat.group.getGroupName();
                holder.imvAvatar.setImageResource(R.drawable.ic_broadcast);
            }
            break;
            case SpecialChat.SPECIAL_TYPE_PUBLIC_CHAT: {
                holder.tvCountRequest.setVisibility(View.GONE);
                holder.tvCountMsg.setVisibility(View.GONE);
                holder.imvStatus.setVisibility(convertView.GONE);
                holder.imvAvatar.setVisibility(convertView.GONE);
                holder.iconChannel.setVisibility(convertView.VISIBLE);
                name = specialChat.group.getGroupName();
//                Utils.displayAvatarGroup(context, specialChat.group, holder.imvAvatar, true);
            }
            break;
            case SpecialChat.SPECIAL_TYPE_FAVORITE_CHAT: {
                holder.tvCountRequest.setVisibility(View.GONE);
                holder.tvCountMsg.setVisibility(View.GONE);
                holder.imvStatus.setVisibility(convertView.GONE);
                holder.imvAvatar.setVisibility(convertView.VISIBLE);
                holder.iconChannel.setVisibility(convertView.GONE);
                if (specialChat.conversation.getChatType() == Constant.CHAT_TYPE_PRIVATE) {
                    AzContact contact = UserManager.getInstance().getContactUserId(specialChat.conversation.getUserId());
                    if (contact != null) {
                        Utils.displayAvatar(context, contact, holder.imvAvatar, true);
                        name = contact.getName();
                    } else {
                        contact = new AzContact();
                        contact.setName(name);
                        if (specialChat.conversation.getAvatar() != null)
                            contact.setAvatar(specialChat.conversation.getAvatar());
                        Utils.displayAvatar(context, contact, holder.imvAvatar, true);
                    }
                }
                if (specialChat.conversation.getChatType() == Constant.CHAT_TYPE_GROUP) {
                    holder.imvAvatar.setVisibility(convertView.VISIBLE);
                    holder.iconChannel.setVisibility(convertView.GONE);
                    Group group = Common.userDb.getGroupByGroupId(specialChat.conversation.getUserId());
                    if (group == null) {
                        return convertView;
                    } else {
                        name = group.getGroupName();
                        Utils.displayAvatarGroup(context, group, holder.imvAvatar, true);
                    }
                }
            }
            break;
            case SpecialChat.SPECIAL_TYPE_LIVE_SUPPORT:
                holder.tvCountRequest.setVisibility(View.GONE);
                holder.imvAvatar.setVisibility(convertView.VISIBLE);
                holder.imvAvatar.setImageResource(R.drawable.azstack_avatar_default);
                holder.imvStatus.setVisibility(convertView.VISIBLE);
                holder.iconChannel.setVisibility(convertView.GONE);
                name = data.get(position).conversation.getName();
                if (specialChat.conversation.getState() == 1) {
                    holder.imvStatus.setImageResource(R.drawable.shap_status_online);
                } else {
                    holder.imvStatus.setImageResource(R.drawable.shap_status_offline);
                }
                if (specialChat.conversation.getTotalUnread() > 0) {
                    holder.tvCountMsg.setVisibility(View.VISIBLE);
                    holder.tvCountMsg.setText(specialChat.conversation.getTotalUnread() + "");
                } else {
                    holder.tvCountMsg.setVisibility(View.GONE);
                }

                break;
            default:
                break;
        }
        if (position == data.size() - 1) {
            holder.vDilivery.setVisibility(View.GONE);
        } else {
            SpecialChat specialChat1 = data.get(position + 1);
            if (specialChat1 != null && specialChat1.type == SpecialChat.SPECIAL_TYPE_TITLE) {
                holder.vDilivery.setVisibility(View.GONE);
            }
        }
        holder.tvName.setText(name);
        return convertView;
    }

    private static class ConversationHolder {
        TextView tvName, tvCountMsg, tvCountRequest;
        ImageView imvAvatar;
        TextView tvTitle;
        TextView iconChannel;
        ImageView imAdd;
        View vContent, vTitle;
        View vDilivery;
        ImageView imvStatus;
    }
}
