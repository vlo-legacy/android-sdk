package com.chatsdk.network.worker.message;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

import com.chatsdk.AzStackClient;
import com.chatsdk.R;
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

public class MessageSticker extends ProcessorBase {
    /**
     * Luu y o day name chinh la duong dan cua file imv VD: 2/009.png; 3/006.png
     */
    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            int msgId = packet.getFieldInt("id");
            int fromUserId = packet.getFieldInt("from");
            if (Common.messageDb.isMessageExist(String.valueOf(msgId), String.valueOf(fromUserId))) {
                return;
            }

            NotifyService.notifyPresence(fromUserId, Constant.STATUS_ONLINE, 0);

            String name = packet.getFieldString("imgName");
            int catId = packet.getFieldInt("catId");
            long time = packet.optFieldInt("time", 0);
            Date date;
            if (time > 0) {
                date = new Date(time * 1000);
            } else {
                date = new Date();
            }

            // Neu user chua co trong map thi lay thong tin
            AzContact fromUser = UserManager.getInstance().getContactUserId(fromUserId);
            if (fromUser != null) {
                receiveSticker(msgId, fromUserId, catId, name, date);
            } else {
                WaitForUserInfoPacket.put(fromUserId, packet);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public static void receiveSticker(int msgId, int userId, int catId, String stickerName, Date date) {
        // Save message to db
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);

        IMMessage imMessage = new IMMessage(userId, Common.userId, Common.context.getString(R.string.chatsdk_emotion), strTime,
                Constant.TYPE_STICKER_INCOME, Constant.CHAT_TYPE_PRIVATE);
        imMessage.setMsgId(msgId);
        imMessage.setState(Constant.MESSAGE_DELIVERED);
        imMessage.setIsRead(Constant.MESSAGE_UNREAD);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setStickerCategory(catId);
        imMessage.setStickerName(stickerName);
        imMessage.setCreated(date.getTime());
        String path = "";
        if (catId == 1) {
            // path = "assets://01/" + imMessage.getStickerName();
//			if (stickerName.charAt(0) == '0') {
//				stickerName = stickerName.substring(1, 2);
//			} else {
//				stickerName = stickerName.substring(0, 2);
//			}
            stickerName = stickerName.substring(0, stickerName.indexOf('.'));
            path = "drawable://" + Constant.Stickers.stickerDefault[Integer.valueOf(stickerName) - 1];
        } else {
            File file = new File(Common.stickerPath + "/" + catId + "/" + stickerName);
            if (file.exists()) {
                path = "file://" + Common.stickerPath + "/" + catId + "/" + stickerName;
            } else {
                path = Constant.URL_STICKER + catId + "/" + stickerName;
            }
        }
        imMessage.setPath(path);
        int messageId = Common.messageDb.insertMessage(imMessage);
        imMessage.setId(messageId);

        int conId = 0;
        Conversation conversation = Common.messageDb.getConversationByUserId(userId, Constant.CHAT_TYPE_PRIVATE);
        boolean isExist;
        int totalUnread = 0;
        if (conversation != null) {
            isExist = true;
            conId = conversation.getId();
            totalUnread = conversation.getTotalUnread();
        } else {
            isExist = false;
            conversation = new Conversation();
        }
        conversation.setUserId(userId);
        conversation.setChatType(Constant.CHAT_TYPE_PRIVATE);
        conversation.setText(imMessage.getText());
        conversation.setDatetime(imMessage.getDatetime());
        conversation.setType(Constant.TYPE_STICKER_INCOME);
        conversation.setLastMsgId(msgId);
        conversation.setMsgType(Constant.CON_MSG_RECEIVE);
        if (conversation.getLastMsgUnread() == 0 && (conversation.getChatType() != Common.chatType || conversation.getUserId() != Common.chatId)) {
            conversation.setLastMsgUnread(imMessage.getCreated());
        }
        conversation.setShortDate(Utils.getConversationTime(imMessage.getDatetime(), Common.context));
        AzContact contact = UserManager.getInstance().getContactUserId(userId);
        if (contact != null) {
            String name = contact.getName();

            conversation.setName(name);
            conversation.setAvatar(contact.getAvatar());
        }
        conversation.setState(Constant.MESSAGE_DELIVERED);
        conversation.setTotalUnread(totalUnread + 1);
        if (isExist) {
            Common.messageDb.updateConversation(conversation);
        } else {
            conId = Common.messageDb.insertConversation(conversation);
        }
        imMessage.setConversationId(conId);
        Common.messageDb.updateConversationId(imMessage);

        NotifyService.notifyHaveMessage(imMessage);
        HaveMessage.sendReport(msgId, userId);

        if (AzStackClient.getInstance().getCountNotifyListener() != null) {
            //get list message
            AzStackClient.getInstance().getCountNotifyListener().onUpdateCountNotify(Common.messageDb.getCountMessageUnread());
        }
    }

    public static void receiveStickerFromMe(int msgId, int userId, int catId, String stickerName, Date date) {
        // Save message to db
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);

        IMMessage imMessage = new IMMessage(Common.userId, userId, Common.context.getString(R.string.chatsdk_emotion), strTime,
                Constant.TYPE_STICKER_SENT, Constant.CHAT_TYPE_PRIVATE);
        imMessage.setMsgId(msgId);
        imMessage.setState(Constant.MESSAGE_SENDING);
        imMessage.setIsRead(Constant.MESSAGE_READ);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setStickerCategory(catId);
        imMessage.setStickerName(stickerName);
        imMessage.setSenderId(Common.userId);
        String path = "";
        if (catId == 1) {
            stickerName = stickerName.substring(0, stickerName.indexOf('.'));
            path = "drawable://" + Constant.Stickers.stickerDefault[Integer.valueOf(stickerName) - 1];
        } else {
            File file = new File(Common.stickerPath + "/" + catId + "/" + stickerName);
            if (file.exists()) {
                path = "file://" + Common.stickerPath + "/" + catId + "/" + stickerName;
            } else {
                path = Constant.URL_STICKER + catId + "/" + stickerName;
            }
        }
        imMessage.setPath(path);
        int messageId = Common.messageDb.insertMessage(imMessage);
        imMessage.setId(messageId);

        int conId = 0;
        Conversation conversation = Common.messageDb.getConversationByUserId(userId, Constant.CHAT_TYPE_PRIVATE);
        boolean isExist = false;
        if (conversation != null) {
            isExist = true;
            conId = conversation.getId();
        } else {
            isExist = false;
            conversation = new Conversation();
        }
        conversation.setUserId(userId);
        conversation.setChatType(Constant.CHAT_TYPE_PRIVATE);
        conversation.setText(imMessage.getText());
        conversation.setDatetime(imMessage.getDatetime());
        conversation.setType(Constant.TYPE_STICKER_SENT);
        conversation.setLastMsgId(msgId);
        conversation.setMsgType(Constant.CON_MSG_SEND);
        conversation.setLastMsgUnread(0);
        conversation.setShortDate(Utils.getConversationTime(imMessage.getDatetime(), Common.context));
        AzContact contact = UserManager.getInstance().getContactUserId(userId);
        if (contact != null) {
            String name = contact.getName();

            conversation.setName(name);
            conversation.setAvatar(contact.getAvatar());
        }
        conversation.setState(Constant.MESSAGE_SENDING);
        conversation.setTotalUnread(0);
        if (isExist) {
            Common.messageDb.updateConversation(conversation);
        } else {
            conId = Common.messageDb.insertConversation(conversation);
        }
        imMessage.setConversationId(conId);
        Common.messageDb.updateConversationId(imMessage);

        NotifyService.notifyHaveMessageFromMe(imMessage);
//        HaveMessage.sendReport(msgId, userId);
    }
}
