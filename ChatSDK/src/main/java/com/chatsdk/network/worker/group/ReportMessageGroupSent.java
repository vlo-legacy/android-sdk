package com.chatsdk.network.worker.group;

import java.sql.Date;
import java.text.SimpleDateFormat;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DateTimeUtils;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

/**
 * @author Zaider
 */
public class ReportMessageGroupSent extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        // MESSAGE BODY = MESSAGE_CHAT_GROUP | DATA={"r":2,"msgId":3,"group":9}
        if (packet.getLength() < 10) {
            return;
        }
        packet.decodeJson();
        try {
            int msgId = packet.getFieldInt(Constant.ChatGroup.Data.GROUP_MSG_ID);
            int r = packet.getFieldInt(Constant.ChatGroup.Data.RESULT);
            int groupId = packet.getFieldInt(Constant.ChatGroup.Data.GROUP_ID);
            long created = (long) packet.getField("created");

            // Neu chua co group thi lay thong tin
            // Cho` cho den khi co thong tin group thi moi put tin nhan
            // dau tien check de lay groupinfo truoc da
            if (!MakeChatGroupNotification.checkAndGetGroupInfo(groupId, packet))
                return;

//            TimerTask task = PacketSenderThread.timerTasks.get(msgId);
//            if (task != null) {
//                PacketSenderThread.timerTasks.remove(msgId);
//                task.cancel();
//            }

            int state = Constant.MESSAGE_SENDING;
            IMMessage imMessage = Common.messageDb.getMessageByMsgId(msgId, groupId);
            Conversation conversation = Common.messageDb.getConversationByUserId(groupId, Constant.CHAT_TYPE_GROUP);
            if (imMessage.getState() != Constant.MESSAGE_DELIVERED && imMessage.getState() != Constant.MESSAGE_SENT
                    && imMessage.getState() != Constant.MESSAGE_DELETED) {
                if (imMessage.getState() == Constant.MESSAGE_SCHEDULE) {
                    imMessage.setShortDate(imMessage.getStrScheduleTime());
                    Date date = new Date(imMessage.getScheduleTime());
                    SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
                    String strTime = format.format(date);
                    imMessage.setDatetime(strTime);
                    conversation.setShortDate(imMessage.getStrScheduleTime());
                }

                imMessage.setCreated(created);
                imMessage.setDatetime(DateTimeUtils.getStringTime(new java.util.Date(created)));
                imMessage.setShortDate(DateTimeUtils.getTime(new java.util.Date(created)));

                if (r == 1 || r == 0) {
                    state = Constant.MESSAGE_SENT;
                } else if (r == -3 || r == -2) {
                    state = Constant.MESSAGE_BLOCK;
                }
                // Update message sent
                imMessage.setState(state);
                Common.messageDb.updateMessageState(imMessage);

                // Update conversation sent
                if (conversation != null) {
                    if (conversation.getLastMsgId() > 0) {
                        if (imMessage.getMsgId() == conversation.getLastMsgId()) {
                            conversation.setState(Constant.MESSAGE_SENT);
                            Common.messageDb.updateConversationState(conversation);
                        }
                    } else {
                        String msgTime = imMessage.getDatetime();
                        String conTime = conversation.getDatetime();
                        if (msgTime.compareTo(conTime) >= 0) {
                            conversation.setState(Constant.MESSAGE_SENT);
                            Common.messageDb.updateConversationState(conversation);
                        }
                    }
                }
                NotifyService.notifyMessageSent(r, msgId, groupId, state, imMessage);
                if (ChatSdkClient.getInstance().getChatSdkReportSentMessageListener() != null && conversation != null)
                    ChatSdkClient.getInstance().getChatSdkReportSentMessageListener().onUpdateState(msgId, conversation.getId(), Constant.MESSAGE_SENT);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
