package com.chatsdk.network.worker.message;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.json.JSONException;

import com.chatsdk.AzStackClient;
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

public class ReceiveLocation extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            int userId = packet.getFieldInt("from");
            int msgId = packet.getFieldInt("id");
            if (Common.messageDb.isMessageExist(String.valueOf(msgId), String.valueOf(userId))) {
                return;
            }

            NotifyService.notifyPresence(userId, Constant.STATUS_ONLINE, 0);

            // Neu user chua co trong map thi lay thong tin
            AzContact fromUser = UserManager.getInstance().getContactUserId(userId);
            if (fromUser != null) {
                // synchronized (Common.lock) {
                String address = packet.getFieldString("addr");
                String latitude = packet.getFieldString("lat");
                String longitude = packet.getFieldString("long");
                long time = packet.optFieldInt("time", 0);
                Date date;
                if (time > 0) {
                    date = new Date(time * 1000);
                } else {
                    date = new Date();
                }

                SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
                String strTime = format.format(date);
                IMMessage imMessage = new IMMessage(userId, Common.userId, address, strTime,
                        Constant.TYPE_LOCATION_INCOME, Constant.CHAT_TYPE_PRIVATE);
                imMessage.setMsgId(msgId);
                imMessage.setLatitude(latitude);
                imMessage.setLongitude(longitude);
                imMessage.setAddress(address);
                imMessage.setPath("");
                imMessage.setIsRead(Constant.MESSAGE_UNREAD);
                imMessage.setShortDate(DateTimeUtils.getTime(date));
                imMessage.setCreated(date.getTime());
                int messageId = Common.messageDb.insertMessage(imMessage);
                imMessage.setId(messageId);

                // Save conversation
                int conId = 0;
                Conversation conversation = Common.messageDb
                        .getConversationByUserId(userId, Constant.CHAT_TYPE_PRIVATE);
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
                conversation.setText(address);
                conversation.setDatetime(strTime);
                conversation.setLastMsgId(msgId);
                conversation.setMsgType(Constant.CON_MSG_RECEIVE);
                conversation.setType(Constant.TYPE_LOCATION_INCOME);
                conversation.setChatType(Constant.CHAT_TYPE_PRIVATE);
                conversation.setTotalUnread(totalUnread + 1);
                if (conversation.getLastMsgUnread() == 0 && (conversation.getChatType() != Common.chatType || conversation.getUserId() != Common.chatId)) {
                    conversation.setLastMsgUnread(imMessage.getCreated());
                }
                if (Common.context != null) {
                    conversation.setShortDate(Utils.getConversationTime(strTime, Common.context));
                }
                String name = fromUser.getName();

                conversation.setName(name);
                conversation.setAvatar(fromUser.getAvatar());
                if (isExist) {
                    Common.messageDb.updateConversation(conversation);
                } else {
                    conId = Common.messageDb.insertConversation(conversation);
                }

                imMessage.setConversationId(conId);
                Common.messageDb.updateConversationId(imMessage);

                // notify new messages
                NotifyService.notifyHaveMessage(imMessage);
                // Send message report
                HaveMessage.sendReport(msgId, userId);

                if (AzStackClient.getInstance().getCountNotifyListener() != null) {
                    //get list message
                    AzStackClient.getInstance().getCountNotifyListener().onUpdateCountNotify(Common.messageDb.getCountMessageUnread());
                }
            } else {
                WaitForUserInfoPacket.put(userId, packet);
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

}
