package com.chatsdk.network.worker.group;

import org.json.JSONArray;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.business.GroupManager;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.WaitForUserInfoPacket;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.Group;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.GroupNotifyService;

/**
 * @author Zaider
 *         DATA={"msgSender":34405,"group":27,"msgId":52659115}
 */
public class ReportMessageGroupDelivered extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            // sender la nguoi gui tin nhan
            // from la nguoi gui report
            int msgId = packet.getFieldInt(Constant.ChatGroup.Data.GROUP_MSG_ID);
            // int senderId =
            // packet.getFieldInt(Constant.ChatGroup.Data.GROUP_SENDER);
            int reportUserId = packet.getFieldInt(Constant.ChatGroup.Data.GROUP_FROM);
            int groupId = packet.getFieldInt(Constant.ChatGroup.Data.GROUP_ID);

            // Neu chua co group thi lay thong tin
            // Cho` cho den khi co thong tin group thi moi put tin nhan
            // dau tien check de lay groupinfo truoc da
            if (!MakeChatGroupNotification.checkAndGetGroupInfo(groupId, packet))
                return;

            // check xem thang from co khong
            Group groupCheck = GroupManager.getInstance().getGroupOrMakeNewById(groupId);
            AzContact fromUser = UserManager.getInstance().getContactUserId(reportUserId);
            if (fromUser == null) {
                groupCheck.putUserId(reportUserId);
                WaitForUserInfoPacket.put(reportUserId, packet);
                return;
            } else {
                groupCheck.removeUserId(reportUserId);
            }

            IMMessage imMessage = Common.messageDb.getMessageByMsgId(msgId, groupId);
            if (imMessage != null && imMessage.getState() != Constant.MESSAGE_DELETED) {
                imMessage.setState(Constant.MESSAGE_DELIVERED);
                String groupDiliveryId = "";
                if (imMessage.getGroupDiliveryId() != null)
                    groupDiliveryId = imMessage.getGroupDiliveryId();

                if (groupDiliveryId != null && groupDiliveryId.length() == 0)
                    groupDiliveryId = "[]";
                JSONArray jsonArray = new JSONArray(groupDiliveryId);
                jsonArray.put(reportUserId);
                imMessage.setGroupDiliveryId(jsonArray.toString());
                imMessage.setGroupNumDilivery(jsonArray.length());
                Common.messageDb.updateMessageState(imMessage);

                // Update conversation delivered
                Conversation conversation = Common.messageDb.getConversationByUserId(groupId, Constant.CHAT_TYPE_GROUP);
                if (conversation != null) {
                    if (conversation.getLastMsgId() > 0) {
                        if (imMessage.getMsgId() == conversation.getLastMsgId()) {
                            conversation.setState(Constant.MESSAGE_DELIVERED);
                            Common.messageDb.updateConversationState(conversation);
                        }
                    } else {
                        String msgTime = imMessage.getDatetime();
                        String conTime = conversation.getDatetime();
                        if (msgTime.compareTo(conTime) >= 0) {
                            conversation.setState(Constant.MESSAGE_DELIVERED);
                            Common.messageDb.updateConversationState(conversation);
                        }
                    }
                }
                GroupNotifyService.notifyMessageGroupDelivered(msgId, groupId, imMessage.getGroupNumDilivery());
                if (ChatSdkClient.getInstance().getChatSdkReportSentMessageListener() != null && conversation != null)
                    ChatSdkClient.getInstance().getChatSdkReportSentMessageListener().onUpdateState(msgId, conversation.getId(), Constant.MESSAGE_DELIVERED);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
