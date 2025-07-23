package com.chatsdk.network.worker.message;

import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.Date;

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
 *
 */
public class ReportMessageSent extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        // MESSAGE BODY = 4byte msgId (int); 4byte toUserId (int); 2byte result; 8byte msgCreatedTime (long)
        // (short)
        if (packet.getLength() < 18) {
            return;
        }
        ByteBuffer buffer = ByteBuffer.allocate(packet.getLength());
        buffer.put(packet.getData());
        buffer.flip();

        int msgId = buffer.getInt();
        int fromUserId = buffer.getInt();
        int r = buffer.getShort();
        long time = buffer.getLong();

//        TimerTask task = PacketSenderThread.timerTasks.get(msgId);
//        if (task != null) {
//            PacketSenderThread.timerTasks.remove(msgId);
//            task.cancel();
//        }

        int state = Constant.MESSAGE_SENDING;
        IMMessage imMessage = Common.messageDb.getMessageByMsgId(msgId, fromUserId);
        Conversation conversation = Common.messageDb.getConversationByUserId(fromUserId, Constant.CHAT_TYPE_PRIVATE);
        if (imMessage.getState() != Constant.MESSAGE_DELIVERED && imMessage.getState() != Constant.MESSAGE_SENT
                && imMessage.getState() != Constant.MESSAGE_DELETED) {
            boolean isUpdateConversation = false;
            if (conversation != null) {
                if (conversation.getLastMsgId() > 0) {
                    if (imMessage.getMsgId() == conversation.getLastMsgId()) {
                        isUpdateConversation = true;
                    }
                } else {
                    String msgTime = imMessage.getDatetime();
                    String conTime = conversation.getDatetime();
                    if (msgTime.compareTo(conTime) >= 0) {
                        isUpdateConversation = true;
                    }
                }
            }

            imMessage.setCreated(time);
            imMessage.setDatetime(DateTimeUtils.getStringTime(new Date(time)));
            imMessage.setShortDate(DateTimeUtils.getTime(new Date(time)));
            if (imMessage.getState() == Constant.MESSAGE_SCHEDULE) {
                imMessage.setShortDate(imMessage.getStrScheduleTime());
                Date date = new Date(imMessage.getScheduleTime());
                SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
                String strTime = format.format(date);
                imMessage.setDatetime(strTime);
                conversation.setShortDate(imMessage.getStrScheduleTime());
            }
            if (r == 1 || r == 0) {
                state = Constant.MESSAGE_SENT;
            } else if (r == -3 || r == -2) {
                state = Constant.MESSAGE_BLOCK;
            }
            // Update message sent
            imMessage.setState(state);
            Common.messageDb.updateMessageState(imMessage);

            // Update conversation sent
            if (isUpdateConversation) {
                conversation.setState(state);
                Common.messageDb.updateConversationState(conversation);
            }
            NotifyService.notifyMessageSent(r, msgId, fromUserId, state, imMessage);

            if (ChatSdkClient.getInstance().getChatSdkReportSentMessageListener() != null && conversation != null)
                ChatSdkClient.getInstance().getChatSdkReportSentMessageListener().onUpdateState(msgId, conversation.getId(), Constant.MESSAGE_SENT);
        }
    }
}
