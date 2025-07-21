package com.chatsdk.network.worker.group;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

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

public class LeaveChatGroupNotification extends ProcessorBase {

//    LEAVE_CHAT_GROUP_NOTIFICATION | DATA={"created":1456202287561,"groupAvatar":"","leaveUser":36204,"members":[36202,36205,36206],"name":"test ios","admin":36206,"msgId":61618206,"from":36204,"group":302}

    private int ACTION_KICK_MEMBER = 1;
    private int ACTION_KICKED_FROM_GROUP = 2;

    @Override
    public void process(Packet packet) {
        packet.decodeJson();

        try {
            int newAdminId = packet.optFieldInt(Constant.ChatGroup.Data.GROUP_NEW_ADMIN, -1);
            int leaveUserId = packet.getFieldInt("leaveUser");
            int groupId = packet.getFieldInt(Constant.ChatGroup.Data.GROUP_ID);
            int requestId = packet.getFieldInt("from");
            int msgId = packet.optFieldInt("msgId", 0);
            long created = packet.optFieldLong("created", 0L);
            if (created == 0)
                created = System.currentTimeMillis();

            // dau tien check de lay groupinfo truoc da
            if (!MakeChatGroupNotification.checkAndGetGroupInfo(groupId, packet))
                return;

            // check xem thang from co khong
            Group groupCheck = GroupManager.getInstance().getGroupOrMakeNewById(groupId);
            AzContact requestUser = UserManager.getInstance().getContactUserId(requestId);
            if (requestUser == null) {
                groupCheck.putUserId(requestId);
                WaitForUserInfoPacket.put(requestId, packet);
                return;
            } else {
                groupCheck.removeUserId(requestId);
            }

            // check xem thang leave co hay khong
            AzContact leaveUser = UserManager.getInstance().getContactUserId(leaveUserId);
            if (leaveUser == null) {
                groupCheck.putUserId(leaveUserId);
                WaitForUserInfoPacket.put(leaveUserId, packet);
                return;
            } else {
                groupCheck.removeUserId(leaveUserId);
            }

            // xem thang newadmin co hay khong
            AzContact adminUser = null;
            if (newAdminId > 0) {
                adminUser = UserManager.getInstance().getContactUserId(newAdminId);
                if (adminUser == null) {
                    groupCheck.putUserId(newAdminId);
                    WaitForUserInfoPacket.put(newAdminId, packet);
                    return;
                } else {
                    groupCheck.removeUserId(newAdminId);
                }
            }

            // check group da san sang chua
            if (!MakeChatGroupNotification.checkGroupReady(groupId, packet))
                return;

            Group group = Common.userDb.getGroupByGroupId(groupId);

            String text = "";
            if (leaveUserId == requestId) {//nguoi khac roi nhom
                if (group != null && group.getPublicChat() == 1) {
                    text = requestUser.getName() + " " + Common.context.getString(R.string.chatsdk_leave_from_channel);
                } else {
                    text = requestUser.getName() + " " + Common.context.getString(R.string.chatsdk_leave_from_group);
                }
            } else {
                text = requestUser.getName() + " " + Common.context.getString(R.string.chatsdk_kick_member) + " "
                        + leaveUser.getName();
            }
            List<AzContact> users = group.getUsers();
            for (AzContact user : users) {
                if (leaveUserId == user.getUserId()) {
                    users.remove(user);
                    group.generationStringUser(users);
                    group.setCount(users.size() - 1);
                    break;
                }
            }
            if (leaveUserId == Common.userId) {
                group.setMemberOfGroup(Group.IS_LEAVE);
            }
            if (newAdminId > 0) {
                group.setAdminId(newAdminId);
            }
            Common.userDb.updateGroup(group);
            makeMsgLeaveGroupSuccessfully(group, requestId, text, msgId, created);
            GroupNotifyService.notifyLeaveGroup(groupId);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    // thanh vien xyz bi moi ra khoi nhom
    private void makeMsgLeaveGroupSuccessfully(Group group, int requestUserId, String text, int msgId, long created) {
        // tao tin nhan notify va insert vao database
        int fromId = group.getGroupId();
        Date date = new Date(created);
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);

        IMMessage imMessage = new IMMessage(fromId, Common.userId, text, strTime, Constant.TYPE_NOTIFICATION,
                Constant.CHAT_TYPE_GROUP);
        imMessage.setIsRead(Constant.MESSAGE_UNREAD);
        if (requestUserId == Common.userId)
            imMessage.setIsRead(Constant.MESSAGE_READ);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setMsgId(msgId);
        imMessage.setCreated(created);
        imMessage.setSenderId(requestUserId);
        Common.messageDb.insertMessage(imMessage);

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
                if (imMessage.getIsRead() == Constant.MESSAGE_UNREAD) {
                    conversation.setLastMsgUnread(imMessage.getCreated());
                } else {
                    conversation.setLastMsgUnread(0);
                }
            }
            if (isExist) {
                Common.messageDb.updateConversation(conversation);
            } else {
                conId = Common.messageDb.insertConversation(conversation);
            }
        }

        imMessage.setConversationId(conId);
        Common.messageDb.updateConversationId(imMessage);
        NotifyService.notifyHaveMessage(imMessage, requestUserId != Common.userId);
    }
}
