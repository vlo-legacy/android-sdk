package com.chatsdk.network.worker.broadcast;

import com.chatsdk.AzStackClient;
import com.chatsdk.AzStackContact;
import com.chatsdk.R;
import com.chatsdk.business.BroadcastManager;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Utils;
import com.chatsdk.common.WaitForUserInfoPacket;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Group;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.listener.AzStackGroupListener;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

import org.json.JSONArray;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author Zaider
 */
public class CreateChatBroadcast extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        packet.decodeJson();

//        Service=CHAT_BROADCAST_CREATE_LIST | DATA={"r":0,"broadcastId":1000,"members":[36476,36479],"name":"Test 1"}

        try {
            int r = packet.optFieldInt(Constant.RESULT, 0);
            String broadcastName = packet.optFieldString("name", "");
            int broadcastId = packet.optFieldInt("broadcastId", 0);
            JSONArray jsonMembers = (JSONArray) packet.getField("members");
//            int adminId = packet.optFieldInt(Constant.ChatGroup.Data.GROUP_ADMIN, 0);

            // Neu chua co group thi lay thong tin
            // Cho` cho den khi co thong tin group thi moi put tin nhan
            // dau tien check de lay groupinfo truoc da
//            if (!MakeChatGroupNotification.checkAndGetGroupInfo(getGroupIdOfSupport, packet))
//                return;

            // check xem thang from co khong
//            Group groupCheck = GroupManager.getInstance().getGroupOrMakeNewById(broadcastId);
//            AzContact fromUser = UserManager.getInstance().getContactUserId(adminId);
//            if (fromUser == null) {
//                groupCheck.putUserId(adminId);
//                WaitForUserInfoPacket.put(packet);
//                return;
//            } else {
//                groupCheck.removeUserId(adminId);
//            }

            Group groupCheck = BroadcastManager.getInstance().getGroupOrMakeNewById(broadcastId);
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

            //tao moi broadcast
            Group group = new Group(broadcastId, broadcastName, null, jsonMembers.toString(), Group.IS_MEMBER);
            // check xem broadcast da co trong database chua
            if (Common.userDb.getBroadcastByBroadcastId(broadcastId) != null) {
                // cap nhat broadcast
                group.setIsGetGroupInfo(1);
                Common.userDb.updateBroadcast(group);
            } else {
                // them moi broadcast
                Common.userDb.insertBroadcast(group);
            }

//            makeConversation(group);

            if (r == 0) {
                NotifyService.notifyCreateBroadcastSuccesfully(broadcastId, 0);
                AzStackGroupListener groupListener = AzStackClient.getInstance().getGroupListener();
                if (groupListener != null) {
                    groupListener.onDoneCreateGroup(broadcastId, r,"");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void makeConversation(Group group) {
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
        text = text + " " + Common.context.getString(R.string.chatsdk_created_the_broadcast);
        text = text + " " + group.getGroupName();

        Date date = new Date();
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);

        // tao tin nhan notify va insert vao database
        IMMessage imMessage = new IMMessage(fromId, Common.userId, text, strTime, Constant.TYPE_NOTIFICATION,
                Constant.CHAT_TYPE_BROADCAST);
//        imMessage.setIsRead(Constant.MESSAGE_UNREAD);
//        if (group.getAdminId() == Common.userId)
//            imMessage.setIsRead(Constant.MESSAGE_READ);
//        imMessage.setShortDate(DateTimeUtils.getTime(date));
//        imMessage.setMsgId();
        Common.messageDb.insertMessage(imMessage);

        // tao va update conversation moi
//        Conversation conversation = Common.messageDb.getConversationByUserId(fromId, Constant.CHAT_TYPE_BROADCAST);
//        boolean isExist;
//        if (conversation == null) {
//            isExist = false;
//            conversation = new Conversation();
//        } else {
//            isExist = true;
//        }
//        int conId = 0;
//        conversation.setUserId(fromId);
//        conversation.setText(text);
//        conversation.setDatetime(strTime);
//        conversation.setMsgType(Constant.CON_MSG_NOTIFICATION);
//        conversation.setType(Constant.TYPE_NOTIFICATION);
//        conversation.setChatType(Constant.CHAT_TYPE_BROADCAST);
//        conversation.setTotalUnread(0);
//        conversation.setName(group.getGroupName());
//        conversation.setAvatar(group.getAvatarSmall());
//        conversation.setShortDate(Utils.getConversationTime(strTime, Common.context));
//        if (isExist) {
//            Common.messageDb.updateConversation(conversation);
//        } else {
//            conId = Common.messageDb.insertConversation(conversation);
//        }
//
//        imMessage.setConversationId(conId);
//        Common.messageDb.updateConversationId(imMessage);
//        NotifyService.notifyHaveMessage(imMessage, group.getAdminId() != Common.userId);
    }
}
