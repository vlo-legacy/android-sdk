package com.chatsdk.network.worker.message;

import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.Date;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.ChatSdkConversation;
import com.chatsdk.ChatSdkMessage;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DateTimeUtils;
import com.chatsdk.common.Utils;
import com.chatsdk.common.WaitForUserInfoPacket;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.network.connect.PacketSenderThread;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

/**
 * @author Zaider
 * @version 1.0
 * 
 */
public class HaveMessage extends ProcessorBase {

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
        if (fromUser != null && fromUser.getChatSdkUserId() != null) {
            // Hien thi tin nhan len giao dien
            NotifyService.notifyPresence(fromUserId, Constant.STATUS_ONLINE, 0);
            haveMsg(msg, msgId, fromUserId, new Date(time), Constant.TYPE_MESSAGE_INCOME);
        } else {
            // packet dang cho` vi chua co UserInfo
            WaitForUserInfoPacket.put(fromUserId, packet);
        }
    }

    public static void haveMsg(String message, int id, int userId, Date date, int messageType) {
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);

        IMMessage imMessage = new IMMessage(userId, Common.userId, message, strTime, messageType,
                Constant.CHAT_TYPE_PRIVATE);
        imMessage.setMsgId(id);
        imMessage.setIsRead(Constant.MESSAGE_UNREAD);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setCreated(date.getTime());
        imMessage.setSenderId(userId);

        int messageId = Common.messageDb.insertMessage(imMessage);
        imMessage.setId(messageId);

        // Save conversation
        Conversation conversation = Common.messageDb.getConversationByUserId(userId, Constant.CHAT_TYPE_PRIVATE);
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
            conversation.setUserId(userId);
            conversation.setText(message);
            conversation.setDatetime(strTime);
            conversation.setLastMsgId(id);
            conversation.setMsgType(Constant.CON_MSG_RECEIVE);
            conversation.setType(messageType);
            conversation.setChatType(Constant.CHAT_TYPE_PRIVATE);
            conversation.setTotalUnread(totalUnread + 1);
            if (conversation.getLastMsgUnread() == 0 && (conversation.getChatType() != Common.chatType || conversation.getUserId() != Common.chatId)) {
                conversation.setLastMsgUnread(imMessage.getCreated());
            }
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
        NotifyService.notifyHaveMessage(imMessage);
        if (ChatSdkClient.getInstance().getChatSdkMessageListener() != null) {
            ChatSdkMessage chatSdkMessage = Utils.gen(imMessage);
            ChatSdkClient.getInstance().getChatSdkMessageListener().onAddMessage(chatSdkMessage);
        }
        if (ChatSdkClient.getInstance().getChatSdkConversationListener() != null) {
            ChatSdkConversation chatSdkConversation = Utils.gen(conversation);
            ChatSdkClient.getInstance().getChatSdkConversationListener().onUpdateConversation(chatSdkConversation);
        }

        sendReport(id, userId);

        if (ChatSdkClient.getInstance().getCountNotifyListener() != null) {
            //get list message
            ChatSdkClient.getInstance().getCountNotifyListener().onUpdateCountNotify(Common.messageDb.getCountMessageUnread());
        }
    }

    public static void sendReport(int msgId, int fromUserId) {
        // MESSAGE_REPORT BODY = 4byte msgId (int); 4byte fromUserId (int)
        Packet reportPacket = new Packet(ServiceType.MESSAGE_REPORT);
        ByteBuffer bufferReport = ByteBuffer.allocate(8);
        bufferReport.putInt(msgId);
        bufferReport.putInt(fromUserId);
        reportPacket.setData(bufferReport.array());
        PacketSenderThread.getInstance().send(reportPacket);
    }
}
