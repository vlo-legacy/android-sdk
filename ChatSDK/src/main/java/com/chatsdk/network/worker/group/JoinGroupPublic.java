package com.chatsdk.network.worker.group;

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

import org.json.JSONArray;
import org.json.JSONException;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author Zaider
 *         response: {"r":0,"group":1007,"created":1434593,"msgId":23456}
 *         - Note:
 *         + r: 0: thành công, -1: group không tồn tại, -2: group không public, -3: group đã full member, -4: user đã có trong group, -5: lỗi hệ thống
 *         CHAT_GROUP_JOIN_PUBLIC | DATA={"created":1463111283740,"groupAvatar":"","members":[36404,36204,36206,36263],"name":"Tantn","admin":36204,"msgId":113504541,"from":36206,"group":357}
 */
public class JoinGroupPublic extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        // CHAT_GROUP_INFO | DATA={"r":0,
        // "members":[{"fullnameAscii":"BomChat","avatar90":"http://s0.bomchat.com/avatar/2014/07/16/1405491166321_ios_file0.jpg","sex":2,"online":0,"fullname":"BomChat","lastVisitDate":1422007687,"userId":1},{"fullnameAscii":"Dau Ngoc Huy","avatar90":"http://s0.bomchat.com/avatar/2014/12/16/1418749096370_ios_file0.jpg","sex":2,"online":1,"fullname":"Đậu Ngọc Huy","lastVisitDate":1422091783,"userId":3},{"phoneNumber":"84984081408","fullnameAscii":"Enca","avatar90":"","sex":1,"online":0,"fullname":"Enca","lastVisitDate":1422007626,"userId":1020}]
        // ,"name":"nhom chat 1","admin":1020,"group":3}
        packet.decodeJson();

        try {
            int r = packet.optFieldInt("r", 0);
            int groupId = packet.getFieldInt("group");
            int msgId = packet.getFieldInt("msgId");
            int from = packet.optFieldInt("from", 0);
            long created = packet.optFieldLong("created", 0L);
            if (created == 0)
                created = System.currentTimeMillis();
            if (from == 0) {
                from = Common.userId;
            }
            if (r != 0) {
                GroupNotifyService.notifyJoinGroup(groupId, r, from);
                return;
            }
            if (from > 0 && from != Common.userId) {
                AzContact fromContact = UserManager.getInstance().getContactUserId(from);
                if (fromContact == null) {
                    WaitForUserInfoPacket.put(from, packet);
                    return;
                }
            }

            JSONArray jsonMember = packet.optFieldArray("members");
            if (jsonMember == null) {
                jsonMember = new JSONArray();
            }

            AzContact me = UserManager.getInstance().getContactUserId(Common.userId);
            Group group = Common.userDb.getGroupByGroupId(groupId);
            if (group == null) {
                WaitForUserInfoPacket.putGroup(groupId, packet);
                return;
            } else if (jsonMember.length() > 0) {
                group.setStringUsers(jsonMember.toString());
                group.setMemberOfGroup(Group.IS_MEMBER);
                Common.userDb.updateGroup(group);
            } else {
                try {
                    jsonMember = new JSONArray(group.getStringUsers());
                    boolean isMeExist = false;
                    for (int i = 0; i < jsonMember.length(); i++) {
                        int userId = jsonMember.getInt(i);
                        if (userId == Common.userId) {
                            isMeExist = true;
                            break;
                        }
                    }
                    if (!isMeExist) {
                        jsonMember.put(Common.userId);
                    }
                    group.setStringUsers(jsonMember.toString());
                    group.setMemberOfGroup(Group.IS_MEMBER);
                    Common.userDb.updateGroup(group);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            String text = "";
            if (from != 0 || from != Common.userId) {
                AzContact fromContact = UserManager.getInstance().getContactUserId(from);
                text = Common.context.getString(R.string.chatsdk_join_to_group, fromContact.getName());
            } else {
                from = Common.userId;
                text = Common.context.getString(R.string.chatsdk_join_to_group, me.getName());
            }

            // tao tin nhan notify va insert vao database
            int fromId = group.getGroupId();
            Date date = new Date(created);
            SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
            String strTime = format.format(date);

            IMMessage imMessage = new IMMessage(fromId, Common.userId, text, strTime, Constant.TYPE_NOTIFICATION,
                    Constant.CHAT_TYPE_GROUP);
            imMessage.setIsRead(Constant.MESSAGE_UNREAD);
            if (from == Common.userId)
                imMessage.setIsRead(Constant.MESSAGE_READ);
            imMessage.setShortDate(DateTimeUtils.getTime(date));
            imMessage.setMsgId(msgId);
            imMessage.setCreated(created);
            imMessage.setSenderId(from);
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
            GroupNotifyService.notifyJoinGroup(groupId, r, from);
            GroupNotifyService.notifyGroupInfo(groupId);
            NotifyService.notifyHaveMessage(imMessage, from != Common.userId);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
