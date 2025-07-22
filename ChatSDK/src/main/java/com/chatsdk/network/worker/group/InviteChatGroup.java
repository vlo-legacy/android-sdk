package com.chatsdk.network.worker.group;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.R;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DateTimeUtils;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.Group;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.listener.ChatSdkGroupListener;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.GroupNotifyService;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * author tantn 24/01/2015
 * data INVITE_CHAT_GROUP | DATA={"r":0,"created":1456370484147,"msgId":61786765,"inviteResult":[{"r":0,"user":36322}],"group":311}
 */
public class InviteChatGroup extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        // INVITE_CHAT_GROUP |
        // DATA={"r":0,"inviteResult":[{"r":1,"user":1},{"r":0,"user":30}],"group":8}
        packet.decodeJson();

        try {
            int r = packet.getFieldInt(Constant.ChatGroup.Data.RESULT);
            int groupId = packet.getFieldInt(Constant.ChatGroup.Data.GROUP_ID);
            JSONArray jsonInvitedResult = (JSONArray) packet.getField(Constant.ChatGroup.Data.GROUP_INVITE_RESULT);
            int msgId = packet.optFieldInt("msgId", 0);

            if (r == Constant.ChatGroup.Invite.RESULT_OK) {// request thanh cong
                // get exist group
                Group group = Common.userDb.getGroupByGroupId(groupId);
                if (group != null) {
                    String strUser = group.getStringUsers();
                    JSONArray jsonUser = new JSONArray(strUser);
                    JSONArray jsonInvited = new JSONArray();
                    for (int i = 0; i < jsonInvitedResult.length(); i++) {
                        JSONObject jsonObject = jsonInvitedResult.getJSONObject(i);
                        int userId = jsonObject.getInt(Constant.ChatGroup.Data.GROUP_USER);
                        int r2 = jsonObject.getInt(Constant.ChatGroup.Data.RESULT);
                        if (r2 == Constant.ChatGroup.Invite.RESULT_OK) {
                            // them thanh cong
                            jsonUser.put(userId);
                            jsonInvited.put(userId);
                        }
                    }
                    // update to db
                    group.setStringUsers(jsonUser.toString());
                    group.setMemberOfGroup(Group.IS_MEMBER);
                    group.setCount(jsonUser.length());
                    Common.userDb.updateGroup(group);

                    // tao msg invited
                    makeNotifyMessage(group, jsonInvited, msgId);

                    GroupNotifyService.notifyInviteChatGroupNotify(groupId);

                }
                GroupNotifyService.notifyInviteChatGroup(r, groupId);

                ChatSdkGroupListener groupListener = ChatSdkClient.getInstance().getGroupListener();
                if (groupListener != null) {
                    groupListener.onDoneAddUsersToGroup(groupId, r);
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void makeNotifyMessage(Group group, JSONArray jsonInvited, int msgId) {
        // tao msg
        AzContact contact = UserManager.getInstance().getContactUserId(Common.userId);
        String text = Common.context.getString(R.string.chatsdk_you);
        if (contact != null) text = contact.getName();
        text = text + " "
                + Common.context.getString(R.string.chatsdk_invited_the_group);

        for (int i = 0; i < jsonInvited.length(); i++) {
            int userId;
            try {
                userId = jsonInvited.getInt(i);
                // new khong co check trong database user
                AzContact userDb = UserManager.getInstance().getContactUserId(userId);
                if (userDb != null) {
                    if (i == 0) {
                        text = text + " " + userDb.getName();
                    } else {
                        text = text + " " + userDb.getName();
                    }
                }
                if (i < jsonInvited.length() - 1) {
                    text = text + ",";
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }

        if (text.charAt(text.length() - 1) == ',') {
            text = text.substring(0, text.length() - 1);
        }

        if (group != null && group.getPublicChat() == 1) {
            text = text + " " + Common.context.getString(R.string.chatsdk_to_channel);
        } else {
            text = text + " " + Common.context.getString(R.string.chatsdk_to_group);
        }

        // tao tin nhan notify va insert vao database
        int fromId = group.getGroupId();
        Date date = new Date();
        date.setTime(date.getTime());
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);

        IMMessage imMessage = new IMMessage(fromId, Common.userId, text, strTime, Constant.TYPE_NOTIFICATION,
                Constant.CHAT_TYPE_GROUP);
        imMessage.setIsRead(Constant.MESSAGE_READ);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setCreated(date.getTime());
        imMessage.setMsgId(msgId);
        imMessage.setId(msgId);
        imMessage.setAddress(text);
        Common.messageDb.insertMessage(imMessage);

        // tao va update conversation moi
        Conversation conversation = Common.messageDb.getConversationByUserId(fromId, Constant.CHAT_TYPE_GROUP);
        boolean isExist;
        boolean isUpdate = true;
        int conId = 0;
        int totalUnread = 0;
        if (conversation != null) {
            conId = conversation.getId();
            String conTime = conversation.getDatetime();
            if (strTime.compareTo(conTime) < 0) {
                isUpdate = false;
            }
            isExist = true;
            totalUnread = conversation.getTotalUnread();
        } else {
            isExist = false;
            conversation = new Conversation();
        }
        if (isUpdate) {
            conversation.setUserId(fromId);
            conversation.setText(text);
            conversation.setDatetime(strTime);
            conversation.setMsgType(Constant.CON_MSG_NOTIFICATION);
            conversation.setType(Constant.TYPE_NOTIFICATION);
            conversation.setChatType(Constant.CHAT_TYPE_GROUP);
            conversation.setTotalUnread(totalUnread);
            conversation.setName(group.getGroupName());
            conversation.setAvatar(group.getAvatarSmall());
            conversation.setShortDate(Utils.getConversationTime(strTime, Common.context));
            conversation.setLastMsgUnread(0);
            if (isExist) {
                Common.messageDb.updateConversation(conversation);
            } else {
                conId = Common.messageDb.insertConversation(conversation);
            }
        }

        imMessage.setConversationId(conId);
        Common.messageDb.updateConversationId(imMessage);
    }
}
