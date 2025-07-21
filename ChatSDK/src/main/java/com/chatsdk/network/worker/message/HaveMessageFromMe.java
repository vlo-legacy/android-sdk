package com.chatsdk.network.worker.message;

import com.chatsdk.AzStackClient;
import com.chatsdk.AzStackConversation;
import com.chatsdk.AzStackMessage;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DateTimeUtils;
import com.chatsdk.common.Utils;
import com.chatsdk.common.WaitForUserInfoPacket;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author Zaider
 * @version 1.0
 * 
 */
public class HaveMessageFromMe extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        // HAVE_MESSAGE BODY = 4byte msgId (int); 4byte fromUserId (int); 8byte time;
        // message (string)
        if (packet.getLength() <= 16) {
            return;
        }

        ByteBuffer buffer = ByteBuffer.allocate(packet.getLength());
        buffer.put(packet.getData());
        buffer.flip();

        int msgId = buffer.getInt();
        int fromUserId = buffer.getInt();
        long time = buffer.getLong();
        if (Common.messageDb.isMessageExist(String.valueOf(msgId), String.valueOf(fromUserId))) {
            return;
        }

        byte[] messageBytes = new byte[packet.getLength() - 16];
        buffer.get(messageBytes);
        String msg;
        try {
            msg = new String(messageBytes, "UTF-8");
        } catch (UnsupportedEncodingException ex) {
            msg = new String(messageBytes);
        }

        // Neu user chua co trong map thi lay thong tin
        AzContact fromUser = UserManager.getInstance().getContactUserId(fromUserId);
        if (fromUser != null && fromUser.getAzStackUserId() != null) {
            // Hien thi tin nhan len giao dien
            haveMsg(msg, msgId, fromUserId, new Date(time), Constant.TYPE_MESSAGE_SENT);
        } else {
            // packet dang cho` vi chua co UserInfo
            WaitForUserInfoPacket.put(fromUserId, packet);
        }

        //set tat ca msg read
        Common.messageDb.updateAllMessagesRead(fromUserId);
    }

    public static void haveMsg(String message, int id, int userId, Date date, int messageType) {
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);

        IMMessage imMessage = new IMMessage(Common.userId, userId, message, strTime, messageType,
                Constant.CHAT_TYPE_PRIVATE);
        imMessage.setMsgId(id);
        imMessage.setIsRead(Constant.MESSAGE_READ);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setCreated(date.getTime());
        imMessage.setSenderId(Common.userId);

        int messageId = Common.messageDb.insertMessage(imMessage);
        imMessage.setId(messageId);

        // Save conversation
        Conversation conversation = Common.messageDb.getConversationByUserId(userId, Constant.CHAT_TYPE_PRIVATE);
        boolean isExist = false;
        boolean isUpdate = true;
        int conId = 0;
        if (conversation != null) {
            conId = conversation.getId();
            isExist = true;
        } else {
            isExist = false;
            conversation = new Conversation();
        }
        if (isUpdate) {
            conversation.setUserId(userId);
            conversation.setText(message);
            conversation.setDatetime(strTime);
            conversation.setLastMsgId(id);
            conversation.setMsgType(Constant.CON_MSG_SEND);
            conversation.setType(messageType);
            conversation.setChatType(Constant.CHAT_TYPE_PRIVATE);
            conversation.setTotalUnread(0);
            conversation.setLastMsgUnread(0);
            AzContact contact = UserManager.getInstance().getContactUserId(userId);
            if (contact != null) {
                String name = contact.getName();

                conversation.setName(name);
                conversation.setAvatar(contact.getAvatar());
            }
            conversation.setShortDate(Utils.getConversationTime(strTime, Common.context));
            if (isExist) {
                Common.messageDb.updateConversation(conversation);
            } else {
                conId = Common.messageDb.insertConversation(conversation);
            }
        }

        imMessage.setConversationId(conId);
        Common.messageDb.updateConversationId(imMessage);

        // Notify new messages
        NotifyService.notifyHaveMessageFromMe(imMessage);
        if (AzStackClient.getInstance().getAzStackMessageListener() != null) {
            AzStackMessage azStackMessage = Utils.gen(imMessage);
            AzStackClient.getInstance().getAzStackMessageListener().onAddMessage(azStackMessage);
        }
        if (AzStackClient.getInstance().getAzStackConversationListener() != null) {
            AzStackConversation azStackConversation = Utils.gen(conversation);
            AzStackClient.getInstance().getAzStackConversationListener().onUpdateConversation(azStackConversation);
        }
    }
}
