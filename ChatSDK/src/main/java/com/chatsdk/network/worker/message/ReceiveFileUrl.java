package com.chatsdk.network.worker.message;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.json.JSONException;

import com.chatsdk.AzStackClient;
import com.chatsdk.R;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DateTimeUtils;
import com.chatsdk.common.Utils;
import com.chatsdk.common.WaitForUserInfoPacket;
import com.chatsdk.database.model.Attachment;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

public class ReceiveFileUrl extends ProcessorBase {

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

            // check forward
            int forwardId = 0;
            String forwardName = "";
            try {
                forwardId = packet.getFieldInt("msgSenderId");
                AzContact forwardContact = UserManager.getInstance().getContactUserId(forwardId);
                if (forwardContact == null) {
                    WaitForUserInfoPacket.put(forwardId, packet);
                } else {
                    forwardName = forwardContact.getName();
                }
            } catch (Exception e) {
            }

            AzContact contact = UserManager.getInstance().getContactUserId(fromUserId);
            if (contact != null) {
                // synchronized (Common.lock) {
                int type = packet.getFieldInt("type");// 1=photo;2=audio;3=video
                String url = packet.getFieldString("url");
                String fileName = "";
                String thumbVideo = "";
                int fileLength = 0;
                String width = "", height = "";
                fileName = packet.optFieldString("fileName", "");
                thumbVideo = packet.optFieldString("thumbnailUrl", "");
                fileLength = packet.optFieldInt("fileLength", 0);
                width = packet.optFieldString("width", "");
                height = packet.optFieldString("height", "");
                double duration = packet.optFieldDouble("duration", 0d);
                long time = packet.optFieldInt("time", 0);

                Date date;
                if (time > 0) {
                    date = new Date(time * 1000);
                } else {
                    date = new Date();
                }

                int msgType = -1;
                String text = "";
                String strMsg = "";

                if (type == 1) {
                    msgType = Constant.TYPE_PICTURE_URL;
                    text = Common.context.getString(R.string.chatsdk_photo_message);
                    strMsg = Common.context.getString(R.string.chatsdk_photo_message);
                } else if (type == 2) {
                    msgType = Constant.TYPE_AUDIO_URL;
                    text = Utils.getCallTime((long) duration * 1000);
                    strMsg = Common.context.getString(R.string.chatsdk_voice_msg);
                } else if (type == 8 || type == 9) {
                    msgType = Constant.TYPE_FILE_INCOME;
                    text = fileName;
                    strMsg = fileName;
                }
//                else if(type == 9){
//                    msgType = Constant.TYPE_VIDEO_INCOME;
//                    text = fileName;
//                    strMsg = fileName;
//                }

                saveFileMessage(url, fromUserId, text, msgType, strMsg, duration, date, msgId, fileLength,
                        forwardId, forwardName, width, height, thumbVideo);
                Utils.sendFileReport(msgId, fromUserId);

                if (AzStackClient.getInstance().getCountNotifyListener() != null) {
                    //get list message
                    AzStackClient.getInstance().getCountNotifyListener().onUpdateCountNotify(Common.messageDb.getCountMessageUnread());
                }
            } else {
                WaitForUserInfoPacket.put(fromUserId, packet);
            }

        } catch (JSONException ex) {
            ex.printStackTrace();
        }
    }

    public static void saveFileMessage(String filePath, int from, String text, int type, String strConversation,
                                       double duration, Date date, int msgId, int length, int forwardId,
                                       String forwardName, String width, String height, String thumbVideo) {
        Attachment attachment = new Attachment();
        attachment.setType(Constant.ATTACHMENT_TYPE_IMAGE);
        attachment.setPath(filePath);
        int attachmentId = Common.messageDb.saveAttachment(attachment);

        SimpleDateFormat sdf = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String datetime = sdf.format(date);
        IMMessage imMessage = new IMMessage(from, Common.userId, text, datetime, type, Constant.CHAT_TYPE_PRIVATE);
        imMessage.setAttachment(attachmentId);
        imMessage.setIsRead(Constant.MESSAGE_UNREAD);
        imMessage.setPath(filePath);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setDuration(duration);
        imMessage.setMsgId(msgId);
        imMessage.setFileSize(length);
        imMessage.setForwardFromId(forwardId);
        imMessage.setForwardFromName(forwardName);
        imMessage.setFileUrl(filePath);
        imMessage.setCreated(date.getTime());
        imMessage.setLatitude(width);
        imMessage.setLongitude(height);
        imMessage.setThumbnailUrl(thumbVideo);
//        imMessage.setThumbnail(thumbVideo);
        // Save message
        int messageId = Common.messageDb.insertMessage(imMessage);
        imMessage.setId(messageId);
        attachment.setMessageId(messageId);
        Common.messageDb.updateMessageId(attachment);

        // Save conversation
        int conId = 0;
        Conversation conversation = Common.messageDb.getConversationByUserId(from, Constant.CHAT_TYPE_PRIVATE);
        boolean isExist = false;
        int totalUnread = 0;
        if (conversation != null) {
            isExist = true;
            conId = conversation.getId();
            totalUnread = conversation.getTotalUnread();
        } else {
            isExist = false;
            conversation = new Conversation();
        }
        AzContact contact = UserManager.getInstance().getContactUserId(from);
        conversation.setUserId(from);
        conversation.setLastMsgId(imMessage.getMsgId());
        conversation.setText(strConversation);
        conversation.setDatetime(datetime);
        conversation.setMsgType(Constant.CON_MSG_RECEIVE);
        conversation.setType(type);
        conversation.setChatType(Constant.CHAT_TYPE_PRIVATE);
        if (conversation.getLastMsgUnread() == 0 && (conversation.getChatType() != Common.chatType || conversation.getUserId() != Common.chatId)) {
            conversation.setLastMsgUnread(imMessage.getCreated());
        }
        conversation.setTotalUnread(totalUnread + 1);
        if (Common.context != null) {
            conversation.setShortDate(Utils.getConversationTime(datetime, Common.context));
        }
        if (contact != null) {
            conversation.setName(contact.getName());
            conversation.setAvatar(contact.getAvatar());
        }
        if (isExist) {
            Common.messageDb.updateConversation(conversation);
        } else {
            conId = Common.messageDb.insertConversation(conversation);
        }

        imMessage.setConversationId(conId);
        Common.messageDb.updateConversationId(imMessage);

        // notify
        NotifyService.notifyHaveMessage(imMessage);
        //ban broad cast update list file
        NotifyService.notifyAddNewFile(imMessage);

        if (AzStackClient.getInstance().getCountNotifyListener() != null) {
            //get list message
            AzStackClient.getInstance().getCountNotifyListener().onUpdateCountNotify(Common.messageDb.getCountMessageUnread());
        }
    }
}
