package com.chatsdk.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.SparseBooleanArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import com.chatsdk.R;
import com.chatsdk.business.RoomManager;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.AzRoom;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.Group;

import java.util.List;

public class ConversationAdapter extends BaseAdapter {
    private Context context;
    private List<Conversation> data;
    private LayoutInflater inflater;
    private boolean isDeleteMode = false;
    private SparseBooleanArray mSelectedItemsIds;
    private int mType;

    public ConversationAdapter(Context ctx, List<Conversation> data, int type) {
        context = ctx;
        this.data = data;
        mSelectedItemsIds = new SparseBooleanArray();
        inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        mType = type;
    }

    public void setConversations(List<Conversation> data) {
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

    public void toggleSelection(int position) {
        selectView(position, !mSelectedItemsIds.get(position));
    }

    public void removeSelection() {
        isDeleteMode = false;
        mSelectedItemsIds = new SparseBooleanArray();
        notifyDataSetChanged();
    }

    public void selectView(int position, boolean value) {
        if (value)
            mSelectedItemsIds.put(position, value);
        else
            mSelectedItemsIds.delete(position);

        notifyDataSetChanged();
    }

    public int getSelectedCount() {
        return mSelectedItemsIds.size();// mSelectedCount;
    }

    public SparseBooleanArray getSelectedIds() {
        return mSelectedItemsIds;
    }

    public void setDeleteMode() {
        isDeleteMode = true;
        notifyDataSetChanged();
    }

    public boolean getDeleteMode() {
        return isDeleteMode;
    }

    @Override
    public int getViewTypeCount() {
        return 21;
    }

    @SuppressLint("ViewHolder")
    public View getView(final int position, View convertView, ViewGroup parent) {
        ConversationHolder holder;
        final Conversation conversation = data.get(position);
        final int chatType = conversation.getChatType();
        holder = new ConversationHolder();

        if (mType == Constant.CONVERSATION_TYPE_FRAGMENT || mType == Constant.CONVERSATION_TYPE_ACTIVITY) {
            if (convertView == null) {
                holder.view = inflater.inflate(R.layout.azstack_row_conversations, null);
                holder.tvName = (TextView) holder.view.findViewById(R.id.tv_name);
                holder.tvMessage = (TextView) holder.view.findViewById(R.id.tv_message);
                holder.imvAvatar = (ImageView) holder.view.findViewById(R.id.im_avatar);
                holder.vNotify = holder.view.findViewById(R.id.v_notify);
                holder.tvTime = (TextView) holder.view.findViewById(R.id.tv_time);
                holder.tvQuantity = (TextView) holder.view.findViewById(R.id.tv_quantity);
                holder.imvState = (ImageView) holder.view.findViewById(R.id.im_state);
                holder.imvChatType = (ImageView) holder.view.findViewById(R.id.imv_chat_type);
                holder.imvMessageType = (ImageView) holder.view.findViewById(R.id.im_type_message);
                holder.cbSelect = (CheckBox) holder.view.findViewById(R.id.cb_select);
                holder.iconChannel = holder.view.findViewById(R.id.tv_icon_channel);
                holder.view.setTag(holder);
            } else {
                holder = (ConversationHolder) convertView.getTag();
            }

            if (isDeleteMode) {
                holder.cbSelect.setVisibility(View.VISIBLE);
                holder.cbSelect.setChecked(mSelectedItemsIds.get(position));
            } else {
                holder.cbSelect.setVisibility(View.GONE);
            }

            String name = "";
            String message = conversation.getText();
            String time = "";
            int totalUnread = 0;

            int type = conversation.getType();
            if ((message == null || message.trim().equals(""))
                    && (type == Constant.TYPE_PICTURE_INCOME || type == Constant.TYPE_PICTURE_SENT)) {
                message = context.getString(R.string.chatsdk_photo_message);
            }

            holder.imvMessageType.setVisibility(View.GONE);
            holder.tvMessage.setTextColor(context.getResources().getColor(R.color.chatsdk_text_status_row));
            switch (type) {
                case Constant.TYPE_PICTURE_INCOME:
                case Constant.TYPE_PICTURE_SENT:
                case Constant.TYPE_PICTURE_URL:
                    holder.imvMessageType.setVisibility(View.GONE);
                    holder.imvMessageType.setImageResource(R.drawable.azstack_conversation_image);
//                    holder.tvMessage.setTextColor(Constant.Param.APP_COLOR);
                    break;
                case Constant.TYPE_AUDIO_INCOME:
                case Constant.TYPE_AUDIO_SENT:
                case Constant.TYPE_AUDIO_URL:
                    holder.imvMessageType.setVisibility(View.GONE);
                    holder.imvMessageType.setImageResource(R.drawable.azstack_conversation_voice);
//                    holder.tvMessage.setTextColor(Constant.Param.APP_COLOR);
                    break;
//                case Constant.TYPE_VIDEO_SEND:
//                case Constant.TYPE_VIDEO_INCOME:
                case Constant.TYPE_FILE_INCOME:
                case Constant.TYPE_FILE_SENT:
                    holder.imvMessageType.setVisibility(View.GONE);
                    holder.imvMessageType.setImageResource(R.drawable.azstack_conversation_file);
//                    holder.tvMessage.setTextColor(Constant.Param.APP_COLOR);
                    break;
                case Constant.TYPE_STICKER_INCOME:
                case Constant.TYPE_STICKER_SENT:
                    holder.imvMessageType.setVisibility(View.GONE);
                    holder.imvMessageType.setImageResource(R.drawable.azstack_conversation_sticker);
//                    holder.tvMessage.setTextColor(Constant.Param.APP_COLOR);
                    break;
                case Constant.TYPE_LOCATION_INCOME:
                case Constant.TYPE_LOCATION_SENT:
                    holder.imvMessageType.setVisibility(View.GONE);
                    holder.imvMessageType.setImageResource(R.drawable.azstack_conversation_location);
//                    holder.tvMessage.setTextColor(Constant.Param.APP_COLOR);
                    break;
                case Constant.TYPE_MESSAGE_SENT:
                case Constant.TYPE_MESSAGE_INCOME:
                case Constant.TYPE_MESSAGE_SENT_L:
                case Constant.TYPE_MESSAGE_INCOME_L:
                    holder.imvMessageType.setVisibility(View.GONE);
                    holder.tvMessage.setTextColor(Constant.Param.TEXT_SUM);
                    break;
                case Constant.TYPE_NOTIFICATION:
                    holder.imvMessageType.setVisibility(View.GONE);
                    holder.imvMessageType.setImageResource(R.drawable.azstack_conversation_notify);
//                    holder.tvMessage.setTextColor(Constant.Param.APP_COLOR);
                    break;
                case Constant.TYPE_CALL_SENT:
                    holder.imvMessageType.setVisibility(View.VISIBLE);
                    holder.imvMessageType.setImageResource(R.drawable.azstack_ic_call_sent);
//                    holder.tvMessage.setTextColor(Constant.Param.APP_COLOR);
                    break;
                case Constant.TYPE_CALL_OUT:
                    holder.imvMessageType.setVisibility(View.VISIBLE);
                    holder.imvMessageType.setImageResource(R.drawable.azstack_ic_callout);
//                    holder.tvMessage.setTextColor(Constant.Param.APP_COLOR);
                    break;
                case Constant.TYPE_CALL_TO:
                    holder.imvMessageType.setVisibility(View.VISIBLE);
                    if (conversation.getState() == Constant.MESSAGE_CALL_MISSED) {
                        holder.imvMessageType.setImageResource(R.drawable.azstack_ic_call_miss);
                        holder.tvMessage.setTextColor(Constant.Param.RED_COLOR);
                    } else {
                        holder.imvMessageType.setImageResource(R.drawable.azstack_ic_call_to);
//                        holder.tvMessage.setTextColor(Constant.Param.APP_COLOR);
                    }
                    break;
                default:
                    holder.imvMessageType.setVisibility(View.GONE);
                    break;
            }
            time = conversation.getShortDate();

            holder.imvAvatar.setVisibility(View.VISIBLE);
            holder.iconChannel.setVisibility(View.GONE);
            switch (chatType) {
                case Constant.CHAT_TYPE_PRIVATE: {
                    name = conversation.getName();
                    AzContact contact = UserManager.getInstance().getContactUserId(conversation.getUserId());
                    if (contact != null) {
                        Utils.displayAvatar(context, contact, holder.imvAvatar, true);
                        name = contact.getName();
                    } else {
                        contact = new AzContact();
                        contact.setName(name);
                        if (conversation.getAvatar() != null)
                            contact.setAvatar(conversation.getAvatar());
                        Utils.displayAvatar(context, contact, holder.imvAvatar, true);
                    }
                    holder.imvChatType.setVisibility(View.GONE);
                    holder.tvMessage.setText(message);
                }
                break;
                case Constant.CHAT_TYPE_GROUP: {
                    Group group = Common.userDb.getGroupByGroupId(conversation.getUserId());
                    if (group == null) {
                        return holder.view;
                    } else if (group.getPublicChat() == 0) {
                        name = group.getGroupName();
                        Utils.displayAvatarGroup(context, group, holder.imvAvatar, true);
                    } else if (group.getPublicChat() > 0) {
                        name = group.getGroupName();
                        holder.imvAvatar.setVisibility(View.GONE);
                        holder.iconChannel.setVisibility(View.VISIBLE);
//                        Utils.displayAvatarChannel(context, group, holder.imvAvatar);
                    }
                    holder.imvChatType.setVisibility(View.GONE);

                    //detect nguoi gui
                    int index = message.indexOf(":") + 1;
                    SpannableString spanTextHelp = new SpannableString(message);
                    if (index > 0) {
                        spanTextHelp.setSpan(new ForegroundColorSpan(0xff67686b), 0, index, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                        spanTextHelp.setSpan(new StyleSpan(Typeface.BOLD), 0, index, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                        ;
                    }
                    holder.tvMessage.setText(spanTextHelp);
                }
                break;
                case Constant.CHAT_TYPE_ROOM: {
                    AzRoom room = RoomManager.getInstance().getCurrentRoom();
                    if (room != null)
                        name = room.getRoomName();
                    holder.tvMessage.setText(conversation.getText());
                    holder.imvChatType.setVisibility(View.GONE);
                }
                break;
                case Constant.CHAT_TYPE_BROADCAST: {
                    Group group = Common.userDb.getBroadcastByBroadcastId(conversation.getUserId());
                    if (group == null) {
                        return holder.view;
                    } else {
                        name = group.getGroupName();
                        Utils.displayAvatarGroup(context, group, holder.imvAvatar, true);
                    }
                    holder.tvMessage.setText(conversation.getText());
                }
                break;
                default:
                    break;
            }

            holder.tvName.setText(name);
            holder.tvTime.setText(time);

            totalUnread = conversation.getTotalUnread();
            if (totalUnread > 0) {
                holder.vNotify.setVisibility(View.VISIBLE);
                String strTotal = String.valueOf(totalUnread);
                holder.tvQuantity.setText(String.valueOf(strTotal));
            } else {
                holder.vNotify.setVisibility(View.GONE);
            }

            int msgType = conversation.getMsgType();
            if (msgType == Constant.CON_MSG_RECEIVE || type == Constant.TYPE_NOTIFICATION || type == Constant.TYPE_CALL_TO
                    || type == Constant.TYPE_CALL_SENT || type == Constant.TYPE_CALL_OUT) {
                holder.imvState.setVisibility(View.GONE);
            } else {
                holder.imvState.setVisibility(View.VISIBLE);
                int state = conversation.getState();
                switch (state) {
                    case Constant.MESSAGE_SENDING:
                        holder.imvState.setImageResource(R.drawable.azstack_message_sending);
                        break;

                    case Constant.MESSAGE_SENT:
                        holder.imvState.setImageResource(R.drawable.azstack_message_sent);
                        break;

                    case Constant.MESSAGE_DELIVERED:
                        holder.imvState.setImageResource(R.drawable.azstack_message_delivered);
                        break;

                    case Constant.MESSAGE_BLOCK:
                        holder.imvState.setImageResource(R.drawable.azstack_message_block);
                        break;
                    case Constant.MESSAGE_DELETED:
                        holder.imvState.setVisibility(View.GONE);
                        break;
                    case Constant.MESSAGE_SEND_ERROR:
                        holder.imvState.setImageResource(R.drawable.azstack_message_error);
                        break;
                    case Constant.MESSAGE_DRAFT: {
                        holder.imvState.setVisibility(View.GONE);
                    }
                    break;
                    default:
                        holder.imvState.setVisibility(View.GONE);
                        break;
                }

                if (type == Constant.TYPE_CALL_SENT || type == Constant.TYPE_CALL_TO || type == Constant.TYPE_CALL_OUT || chatType == Constant.CHAT_TYPE_BROADCAST) {
                    holder.imvState.setVisibility(View.GONE);
                }
            }

            if (mType == Constant.CONVERSATION_TYPE_ACTIVITY) {
                holder.view.setBackgroundColor(mSelectedItemsIds.get(position) ? context
                        .getResources().getColor(R.color.chatsdk_item_selected)
                        : Color.TRANSPARENT);
            }
        } else if (mType == Constant.CONVERSATION_TYPE_FAVORITE_FRAGMENT) {
            if (convertView == null) {
                holder.view = inflater.inflate(R.layout.azstack_row_favorite_conversations, null);
                holder.tvName = (TextView) holder.view.findViewById(R.id.tv_name);
                holder.imvAvatar = (ImageView) holder.view.findViewById(R.id.im_avatar);
                holder.view.setTag(holder);
            } else {
                holder = (ConversationHolder) convertView.getTag();
            }
            String name = "";
            switch (chatType) {
                case Constant.CHAT_TYPE_PRIVATE: {
                    name = conversation.getName();
                    AzContact contact = UserManager.getInstance().getContactUserId(conversation.getUserId());
                    if (contact != null) {
                        Utils.displayAvatar(context, contact, holder.imvAvatar, true);
                        name = contact.getName();
                    } else {
                        contact = new AzContact();
                        contact.setName(name);
                        if (conversation.getAvatar() != null)
                            contact.setAvatar(conversation.getAvatar());
                        Utils.displayAvatar(context, contact, holder.imvAvatar, true);
                    }
                }
                break;
                case Constant.CHAT_TYPE_GROUP: {
                    Group group = Common.userDb.getGroupByGroupId(conversation.getUserId());
                    if (group == null) {
                        return holder.view;
                    } else {
                        name = group.getGroupName();
                        Utils.displayAvatarGroup(context, group, holder.imvAvatar, true);
                    }
                }
                break;
                case Constant.CHAT_TYPE_ROOM: {
                    AzRoom room = RoomManager.getInstance().getCurrentRoom();
                    if (room != null)
                        name = room.getRoomName();
                    if (room == null) {
                        return holder.view;
                    } else {
                        name = room.getRoomName();
                        Utils.displayAvatarRoom(context, room, holder.imvAvatar, true);
                    }

                    holder.imvState.setVisibility(View.GONE);
                }
                break;
                case Constant.CHAT_TYPE_BROADCAST: {
                    Group group = Common.userDb.getBroadcastByBroadcastId(conversation.getUserId());
                    if (group == null) {
                        return holder.view;
                    } else {
                        name = group.getGroupName();
                        Utils.displayAvatarGroup(context, group, holder.imvAvatar, true);
                    }
//                    holder.tvMessage.setText(conversation.getText());
                }
                break;
                default:
                    break;
            }
            holder.tvName.setText(name);
        }
        return holder.view;
    }

    private static class ConversationHolder {
        View view;
        TextView tvName;
        TextView tvTime;
        TextView tvMessage;
        ImageView imvAvatar;
        View vNotify;
        TextView tvQuantity;
        ImageView imvState;
        ImageView imvChatType;
        ImageView imvMessageType;
        CheckBox cbSelect;
        View iconChannel;
    }

    public interface OnDeleteConversation {
        public void onDeleteConversation(int position);
    }
}
