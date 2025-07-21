package com.chatsdk.network.worker.group;

import java.text.SimpleDateFormat;
import java.util.Date;

import com.chatsdk.R;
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
 *         DATA={"name":"Ppppppfff","from":9470,"group":13}
 */
public class RenameGroupNotification extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        // CHAT_GROUP_RENAME | DATA={"r":0,"name":"thu ten moi","group":6}

        packet.decodeJson();

        try {
            String newGroupName = packet.getFieldString(Constant.ChatGroup.Data.GROUP_NAME);
            int groupId = packet.getFieldInt(Constant.ChatGroup.Data.GROUP_ID);
            int fromUserId = packet.getFieldInt(Constant.ChatGroup.Data.GROUP_FROM);
            long created = packet.optFieldLong("created", System.currentTimeMillis());
            int msgId = packet.optFieldInt("msgId", ++Common.messageId);

            // cap nhat db
            // dau tien check de lay groupinfo truoc da
            if (!MakeChatGroupNotification.checkAndGetGroupInfo(groupId, packet))
                return;

            // check group da san sang chua
            if (!MakeChatGroupNotification.checkGroupReady(groupId, packet))
                return;

            Group groupDb = Common.userDb.getGroupByGroupId(groupId);
            groupDb.setGroupName(newGroupName);
            Common.userDb.updateGroup(groupDb);
            AzContact contact = UserManager.getInstance().getContactUserId(fromUserId);
            if (contact == null) {
                contact = UserManager.getInstance().getContactUserId(fromUserId);
            }
            if (contact == null) {
                WaitForUserInfoPacket.putGroup(groupId, packet);
                return;
            }

            makeMsgRenameGroupSuccessfully(groupDb, contact, fromUserId, created, msgId);
            GroupNotifyService.notifyRenameGroupNotify(groupId, newGroupName);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // make message
    private void makeMsgRenameGroupSuccessfully(Group group, AzContact contact, int fromUserId, long created, int msgId) {
        // tao msg
        String text = "";
        if (group != null && group.getPublicChat() == 1) {
            text = contact.getName() + " " + Common.context.getString(R.string.chatsdk_rename_channel_to) + " "
                    + group.getGroupName();
        } else {
            text = contact.getName() + " " + Common.context.getString(R.string.chatsdk_rename_group_to) + " "
                    + group.getGroupName();
        }

        // tao tin nhan notify va insert vao database
        int fromId = group.getGroupId();
        Date date = new Date(created);
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);

        IMMessage imMessage = new IMMessage(fromId, Common.userId, text, strTime, Constant.TYPE_NOTIFICATION,
                Constant.CHAT_TYPE_GROUP);
        imMessage.setIsRead(Constant.MESSAGE_UNREAD);
        if (contact.getUserId() == Common.userId)
            imMessage.setIsRead(Constant.MESSAGE_READ);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setMsgId(msgId);
        int id = Common.messageDb.insertMessage(imMessage);
        imMessage.setId(id);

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
        NotifyService.notifyHaveMessage(imMessage, fromUserId != Common.userId);
        GroupNotifyService.notifyRenameGroup(0, group.getGroupId(), group.getGroupName());
    }
}
