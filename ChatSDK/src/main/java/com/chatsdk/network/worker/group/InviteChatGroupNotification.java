package com.chatsdk.network.worker.group;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.json.JSONArray;
import org.json.JSONException;

import com.chatsdk.R;
import com.chatsdk.business.GroupManager;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DateTimeUtils;
import com.chatsdk.common.Utils;
import com.chatsdk.common.WaitForUserInfoPacket;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.Group;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.GroupNotifyService;
import com.chatsdk.service.NotifyService;

/**
 * @author Zaider
 *         DATA={"admin":9472,"name":"Group 6/2uuu gg"
 *         ,"from":11203,"group":263,"invited"
 *         :[11270],"members":[11181,9618,16268
 *         ,9692,9694,11172,11170,9492,10929,
 *         9691,28201,9851,9472,9473,9474,11270
 *         ,9476,11679,9863,10970,11563,9862,
 *         11073,11510,10291,10968,11443,11075,
 *         11213,11380,11203,9468,9469,9470,9471,10405,11776,9467]}
 */
public class InviteChatGroupNotification extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        packet.decodeJson();

        try {
            int r = packet.optFieldInt("r", 0);
            if (r != 0)
                return;
            JSONArray jsonMembers = (JSONArray) packet.getField(Constant.ChatGroup.Data.GROUP_MEMBER);
            JSONArray jsonInvited = (JSONArray) packet.getField(Constant.ChatGroup.Data.GROUP_INVITED);
            int from = packet.getFieldInt("from");
            int groupId = packet.getFieldInt(Constant.ChatGroup.Data.GROUP_ID);
            int adminId = packet.getFieldInt("admin");
            int msgId = packet.optFieldInt("msgId", 0);

            // dau tien check de lay groupinfo truoc da
            if (!MakeChatGroupNotification.checkAndGetGroupInfo(groupId, packet))
                return;

            Group groupCheck = GroupManager.getInstance().getGroupOrMakeNewById(groupId);

            // check thang adminId co khong
            AzContact adminUser = UserManager.getInstance().getContactUserId(adminId);
            if (adminUser == null) {
                groupCheck.putUserId(adminId);
                WaitForUserInfoPacket.put(adminId, packet);
                return;
            } else {
                groupCheck.removeUserId(adminId);
            }

            // kiem tra xem co member nao null k thi request lay du lieu tu
            // server
            for (int i = 0; i < jsonMembers.length(); i++) {
                int userId = jsonMembers.getInt(i);
                // new khong co check trong database user
                AzContact userDb = UserManager.getInstance().getContactUserId(userId);
                if (userDb == null) {// send request get info to server
                    groupCheck.putUserId(userId);
                    // cap nhat user
                    WaitForUserInfoPacket.put(userId, packet);
                    return;
                } else {
                    groupCheck.removeUserId(userId);
                }
            }

            // kiem tra xem co member nao null k thi request lay du lieu tu
            // server
            for (int i = 0; i < jsonInvited.length(); i++) {
                int userId = jsonMembers.getInt(i);
                // new khong co check trong database user
                AzContact userDb = UserManager.getInstance().getContactUserId(userId);
                if (userDb == null) {// send request get info to server
                    groupCheck.putUserId(userId);
                    // cap nhat user
                    WaitForUserInfoPacket.put(userId, packet);
                    return;
                } else {
                    groupCheck.removeUserId(userId);
                }
            }

            // check thang from co khong
            AzContact fromUser = UserManager.getInstance().getContactUserId(from);
            if (fromUser == null) {
                groupCheck.putUserId(from);
                WaitForUserInfoPacket.put(from, packet);
                return;
            } else {
                groupCheck.removeUserId(from);
            }

            // check group da san sang chua
            if (!MakeChatGroupNotification.checkGroupReady(groupId, packet))
                return;

            if (fromUser.getUserId() == Common.userId) {
                return;
            }

            // update to db
            Group group = Common.userDb.getGroupByGroupId(groupId);
            group.setStringUsers(jsonMembers.toString());
            group.setMemberOfGroup(Group.IS_MEMBER);
            group.setCount(jsonMembers.length());
            Common.userDb.updateGroup(group);

            // tao msg invited
            makeNotifyMessage(group, jsonInvited, fromUser, msgId);
            GroupNotifyService.notifyInviteChatGroupNotify(groupId);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void makeNotifyMessage(Group group, JSONArray jsonInvited, AzContact fromUser, int msgId) {
        // tao msg
        String text = fromUser.getName() + " " + Common.context.getString(R.string.chatsdk_invited_the_group);

        for (int i = 0; i < jsonInvited.length(); i++) {
            int userId;
            try {
                userId = jsonInvited.getInt(i);
                // new khong co check trong database user
                AzContact userDb = UserManager.getInstance().getContactUserId(userId);
                if (userDb != null) {
                    String name = userDb.getName();
                    text = text + " " + name;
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
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);

        IMMessage imMessage = new IMMessage(fromId, Common.userId, text, strTime, Constant.TYPE_NOTIFICATION,
                Constant.CHAT_TYPE_GROUP);
        imMessage.setIsRead(Constant.MESSAGE_UNREAD);
        if (fromUser.getUserId() == Common.userId)
            imMessage.setIsRead(Constant.MESSAGE_READ);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setMsgId(msgId);
        imMessage.setId(msgId);
        imMessage.setSenderId(fromUser.getUserId());

        // tao va update conversation moi
        Conversation conversation = Common.messageDb.getConversationByUserId(fromId, Constant.CHAT_TYPE_GROUP);
        boolean isExist;
        boolean isUpdate = true;
        int conId = 0;
        int totalUnread = imMessage.getIsRead() == Constant.MESSAGE_READ ? 0 : 1;
        if (conversation != null) {
            conId = conversation.getId();
            String conTime = conversation.getDatetime();
            if (strTime.compareTo(conTime) < 0) {
                isUpdate = false;
            }
            isExist = true;
            totalUnread = totalUnread + conversation.getTotalUnread();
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
            if (conversation.getLastMsgUnread() == 0 && (conversation.getChatType() != Common.chatType || conversation.getUserId() != Common.chatId)) {
                conversation.setLastMsgUnread(imMessage.getCreated());
            }
            if (isExist) {
                Common.messageDb.updateConversation(conversation);
            } else {
                conId = Common.messageDb.insertConversation(conversation);
            }
        }

        imMessage.setConversationId(conId);
        Common.messageDb.updateConversationId(imMessage);
        NotifyService.notifyHaveMessage(imMessage, fromUser.getUserId() != Common.userId);
    }
}
