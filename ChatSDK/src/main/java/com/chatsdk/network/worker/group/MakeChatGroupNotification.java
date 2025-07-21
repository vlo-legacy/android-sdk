package com.chatsdk.network.worker.group;

import com.chatsdk.AzStackClient;
import com.chatsdk.AzStackContact;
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
import com.chatsdk.listener.AzStackGroupListener;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.GroupNotifyService;
import com.chatsdk.service.NotifyService;

import org.json.JSONArray;
import org.json.JSONException;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author Zaider
 */

public class MakeChatGroupNotification extends ProcessorBase {
    public static boolean checkAndGetGroupInfo(int groupId, Packet packet) {
        // dau tien check de lay groupinfo truoc da
        Group groupDb = Common.userDb.getGroupByGroupId(groupId);
        if (groupDb != null) {
            // co group roi thi check
            if (groupDb.getIsGetGroupInfo() == Group.IS_NOT_GET) {
                WaitForUserInfoPacket.putGroup(groupId, packet);
                return false;
            } else {
                return true;
            }
        } else {
            WaitForUserInfoPacket.putGroup(groupId, packet);
            return false;
        }
    }

    public static boolean checkGroupReady(int groupId, Packet packet) {
        // check group da san sang chua
        int userIdNeedGet = GroupManager.getInstance().checkGroupReady(groupId);
        if (userIdNeedGet > 0) {
            // chua san sang
            WaitForUserInfoPacket.put(userIdNeedGet, packet);
            return false;
        }
        return true;
    }

    @Override
    public void process(Packet packet) {
        packet.decodeJson();

        try {
            String groupName = packet.getFieldString("name");
            int groupId = packet.getFieldInt("group");
            int adminId = packet.getFieldInt("admin");
            int msgId = packet.optFieldInt("msgId", 0);
            int type = packet.optFieldInt("type", 0);

            String tag = packet.getFieldString("tag");

            // dau tien check de lay groupinfo truoc da
            if (!checkAndGetGroupInfo(groupId, packet))
                return;

            Group groupCheck = GroupManager.getInstance().getGroupOrMakeNewById(groupId);

            // check thang adminId co khong
            AzContact adminUser = UserManager.getInstance().getContactUserId(adminId);
            if (adminUser == null) {
                adminUser = UserManager.getInstance().getContactUserId(adminId);
            }
            if (adminUser == null) {
                groupCheck.putUserId(adminId);
                WaitForUserInfoPacket.put(adminId, packet);
                return;
            } else {
                groupCheck.removeUserId(adminId);
            }

            // get list user in group
            JSONArray jsonMembers = (JSONArray) packet.getField("members");
            List<AzStackContact> azStackContacts = new ArrayList<>();
            for (int i = 0; i < jsonMembers.length(); i++) {
                int userId = jsonMembers.getInt(i);
                // new khong co check trong database user
                AzContact contactDb = UserManager.getInstance().getContactUserId(userId);
                if (contactDb == null) {// send request get info to server
                    groupCheck.putUserId(userId);
                    // cap nhat user
                    WaitForUserInfoPacket.put(userId, packet);
                    return;
                } else {
                    groupCheck.removeUserId(userId);
                    AzStackContact azStackContact = Utils.gen(contactDb);
                    azStackContacts.add(azStackContact);
                }
            }
            // check group da san sang chua
            if (!checkGroupReady(groupId, packet))
                return;

            // tao group moi
            Group group = new Group(groupId, groupName, adminId, null, jsonMembers.toString(), Group.IS_MEMBER);
            group.setTag(tag);
            group.setCount(jsonMembers.length());
            group.setPublicChat(type);
            // check xem group da co trong database chua
            if (Common.userDb.getGroupByGroupId(groupId) != null) {
                // cap nhat group
                group.setIsGetGroupInfo(1);
                Common.userDb.updateGroup(group);
            } else {
                // them moi group
                if (adminId != Common.userId) {
                    // vi da insert trong ban tin makechatgroup
                    group.setIsGetGroupInfo(1);
                    Common.userDb.insertGroup(group);
                }
            }

            // tao conversation moi
            makeConversation(group, msgId, type);

            // send broadcast make chat group
            GroupNotifyService.notifyMakeChatGroup(groupId);


            AzStackGroupListener groupListener = AzStackClient.getInstance().getGroupListener();
            if (AzStackClient.getInstance().getAzStackMakeChatGroupListener() != null)
                AzStackClient.getInstance().getAzStackMakeChatGroupListener().onMakeChatGroupComplete(0, groupId, groupName, azStackContacts, group.getTag());

            if (groupListener != null) {
                groupListener.onDoneCreateGroup(groupId, Constant.ChatGroup.Create.RESULT_NEW_GROUP, group.getTag());
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void makeConversation(Group group, int msgId, int type) {
        int fromId = group.getGroupId();
        String text = "";
        // get admin
        AzContact admin = UserManager.getInstance().getContactUserId(group.getAdminId());
        if (admin == null) {
            admin = UserManager.getInstance().getContactUserId(group.getAdminId());
        }
        if (admin != null) {
            if (admin.getName() != null && admin.getName().length() > 0)
                text = admin.getName();
        }
        if (type == 1) {
            text = text + " " + Common.context.getString(R.string.chatsdk_created_the_channel);
        } else {
            text = text + " " + Common.context.getString(R.string.chatsdk_created_the_group);
        }
        text = text + " " + "\"" + group.getGroupName() + "\"";

        Date date = new Date();
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);

        // tao tin nhan notify va insert vao database
        IMMessage imMessage = new IMMessage(fromId, Common.userId, text, strTime, Constant.TYPE_NOTIFICATION,
                Constant.CHAT_TYPE_GROUP);
        imMessage.setIsRead(Constant.MESSAGE_UNREAD);
        if (group.getAdminId() == Common.userId)
            imMessage.setIsRead(Constant.MESSAGE_READ);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setMsgId(msgId);
        imMessage.setSenderId(group.getAdminId());
        Common.messageDb.insertMessage(imMessage);

        // tao va update conversation moi
        Conversation conversation = Common.messageDb.getConversationByUserId(fromId, Constant.CHAT_TYPE_GROUP);
        boolean isExist = false;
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
            conversation.setGroupId(fromId);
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
        NotifyService.notifyHaveMessage(imMessage, group.getAdminId() != Common.userId);
    }
}
