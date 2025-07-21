package com.chatsdk.network.worker.message;

import java.nio.ByteBuffer;
import java.util.Date;

import com.chatsdk.AzStackClient;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DateTimeUtils;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

public class ReportMessageDelivered extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        // MESSAGE_REPORT BODY = 4byte msgId (int); 4byte fromUserId (int); 8byte time
        if (packet.getLength() < 8) {
            return;
        }

        ByteBuffer buffer = ByteBuffer.allocate(packet.getLength());
        buffer.put(packet.getData());
        buffer.flip();

        // Update message delivered
        int msgId = buffer.getInt();
        int fromUserId = buffer.getInt();
        long time = buffer.getLong();
        IMMessage imMessage = Common.messageDb.getMessageByMsgId(msgId, fromUserId);
        if (imMessage.getState() != Constant.MESSAGE_DELETED) {
            imMessage.setCreated(time);
            imMessage.setDatetime(DateTimeUtils.getStringTime(new Date(time)));
            imMessage.setShortDate(DateTimeUtils.getTime(new Date(time)));
            imMessage.setState(Constant.MESSAGE_DELIVERED);
            Common.messageDb.updateMessageState(imMessage);

            // Update conversation delivered
            Conversation conversation = Common.messageDb
                    .getConversationByUserId(fromUserId, Constant.CHAT_TYPE_PRIVATE);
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
            NotifyService.notifyMessageDelivered(msgId, fromUserId);

            if (AzStackClient.getInstance().getAzStackReportSentMessageListener() != null && conversation != null)
                AzStackClient.getInstance().getAzStackReportSentMessageListener().onUpdateState(msgId, conversation.getId(), Constant.MESSAGE_DELIVERED);
        }
    }
}
