package com.chatsdk.network.worker.broadcast;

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

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Created by VuVan on 13/04/2016.
 */
public class HaveMessageBroadcast extends ProcessorBase {
    @Override
    public void process(Packet packet) {
//        Service=HAVE_MESSAGE_BROADCAST | DATA={"broadcast":1002,"msg":"2222222","fromFullname":"Tien Vu","created":1462777966527,"msgId":68194679,"from":36472,"to":36479,"type":1}

        try {
            packet.decodeJson();
            String msg;
            int broadcastId;
            int type = 0;
            int msgId = 0;
            String url = null;
            double duration = 0;
            int forwardId = 0;
            String forwardName = "";
            String fullname = "";
            long created = 0;
            String width = "", height = "";
            int senderId = 0;
            int toUserId = 0;

            width = packet.optFieldString("width", "");
            height = packet.optFieldString("height", "");
            senderId = packet.getFieldInt(Constant.ChatGroup.Data.GROUP_FROM);
            toUserId = packet.getFieldInt("to");
            msgId = packet.getFieldInt(Constant.ChatGroup.Data.GROUP_MSG_ID);
            broadcastId = packet.getFieldInt("broadcast");
            created = (long) packet.getField("created");
            type = packet.getFieldInt("type");

            if (senderId > 0) {
                AzContact user = UserManager.getInstance().getContactUserId(senderId);
                if (user == null) {
                    WaitForUserInfoPacket.put(senderId, packet);
                    return;
                }
            }

            switch (type) {
                case Constant.TYPE_GROUP_MESSAGE: {
                    msg = packet.getFieldString(Constant.ChatGroup.Data.GROUP_MSG);
                    receiverMessage(fullname, senderId, msg, broadcastId, Constant.TYPE_MESSAGE_INCOME, msgId, created);
                }
                break;
                case Constant.TYPE_GROUP_IMAGE: {
                    url = packet.getFieldString("url");
                    String text = Common.context.getString(R.string.chatsdk_photo_message);
                    receiverFile(url, broadcastId, senderId, text,
                            Constant.TYPE_PICTURE_URL, text, duration, new Date(created), msgId, 0, forwardId, forwardName, null);
                }
                break;
                case Constant.TYPE_GROUP_VOICE: {
                    url = packet.getFieldString("url");
                    duration = packet.optFieldDouble("duration", 0d);
                    String text = Utils.getCallTime((long) duration * 1000);
                    String strMsg = Common.context.getString(R.string.chatsdk_voice_msg);
                    receiverFile(url, broadcastId, senderId, text,
                            Constant.TYPE_AUDIO_URL, strMsg, duration, new Date(created), msgId, 0, forwardId, forwardName, null);
                }
                break;
                case Constant.TYPE_GROUP_STICKER: {
                    String name = packet.getFieldString("imgName");
                    int catId = packet.getFieldInt("catId");
                    receiveSticker(fullname, broadcastId, senderId, catId, name, msgId, created);
                }
                break;
                case Constant.TYPE_GROUP_LOCATION: {
                    String address = packet.optFieldString("addr", Common.context.getString(R.string.chatsdk_location));
                    String latitude = packet.optFieldString("lat", "0");
                    String longitude = packet.optFieldString("long", "0");
                    receiverLocation(fullname, broadcastId, senderId, msgId, latitude, longitude, address, created);
                }
                break;

                case Constant.TYPE_GROUP_VIDEO:
//                {
//                    url = jsonObject.getString("url");
//                    int videoLenght = jsonObject.getInt("fileLength");
//                    String textMessage = jsonObject.getString("fileName");
//                    String textConversation = jsonObject.getString("fileName");
//                    String thumbVideo = jsonObject.getString("thumbnailUrl");
//                    receiverFile(url, broadcastId, userId, textMessage,
//                            Constant.TYPE_VIDEO_INCOME, textConversation, duration, new Date(), msgId, videoLenght,
//                            forwardId, forwardName, thumbVideo);
//                }
//                break;

                case Constant.TYPE_GROUP_FILE: {
                    url = packet.getFieldString("url");
                    int fileLenght = packet.optFieldInt("fileLength", 0);
                    String textMessage = packet.optFieldString("fileName", Common.context.getString(R.string.chatsdk_file_message));
                    String textConversation = packet.optFieldString("fileName", Common.context.getString(R.string.chatsdk_file_message));
                    receiverFile(url, broadcastId, senderId, textMessage,
                            Constant.TYPE_FILE_INCOME, textConversation, duration, new Date(created), msgId, fileLenght,
                            forwardId, forwardName, null);
                }
                break;
                default:
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void receiverMessage(String fullname, int sendId, String message, int broadcastId, int messageType, int msgId, long created) {
        // Save message to db
        Date date = new Date(created);
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);
        IMMessage imMessage = new IMMessage(sendId, Common.userId, message, strTime, messageType,
                Constant.CHAT_TYPE_PRIVATE);
        imMessage.setFullname(fullname);
        imMessage.setMsgId(msgId);
        imMessage.setIsRead(Constant.MESSAGE_UNREAD);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setSenderId(sendId);
        imMessage.setCreated(date.getTime());
        imMessage.setBroadcastId(broadcastId);

        int messageId = Common.messageDb.insertMessage(imMessage);
        imMessage.setId(messageId);

        Conversation conversation = Common.messageDb.getConversationByUserId(sendId, Constant.CHAT_TYPE_PRIVATE);
        boolean isExist = false;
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

        //update conversation
        if (isUpdate) {
            AzContact contact = UserManager.getInstance().getContactUserId(sendId);

            conversation.setUserId(sendId);
            conversation.setText(message);
            conversation.setDatetime(strTime);
            conversation.setType(Constant.TYPE_MESSAGE_INCOME);
            conversation.setChatType(Constant.CHAT_TYPE_PRIVATE);
            conversation.setLastMsgId(imMessage.getMsgId());
            conversation.setMsgType(Constant.CON_MSG_SEND);
            conversation.setShortDate(Utils.getConversationTime(strTime, Common.context));

            if (contact != null) {
                String name = contact.getName();
                conversation.setName(name);
                conversation.setAvatar(contact.getAvatar());
            }
            if (isExist) {
                Common.messageDb.updateConversation(conversation);
            } else {
                conId = Common.messageDb.insertConversation(conversation);
            }
        }
        imMessage.setConversationId(conId);
        Common.messageDb.updateConversationId(imMessage);

        NotifyService.notifyHaveMessage(imMessage);
    }

    public static void receiveSticker(String fullname, int broadcastId, int userId, int catId, String stickerName, int msgId, long created) {
        // Save message to db
        Date date = new Date(created);
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);
        String message = Common.context.getString(R.string.chatsdk_emotion);

        IMMessage imMessage = new IMMessage(userId, Common.userId, message, strTime, Constant.TYPE_STICKER_INCOME,
                Constant.CHAT_TYPE_PRIVATE);
        imMessage.setFullname(fullname);
        imMessage.setMsgId(msgId);
        imMessage.setIsRead(Constant.MESSAGE_UNREAD);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setStickerCategory(catId);
        imMessage.setStickerName(stickerName);
        imMessage.setSenderId(userId);
        imMessage.setCreated(date.getTime());
        imMessage.setBroadcastId(broadcastId);
        String path = "";
        if (catId == 1) {
            stickerName = stickerName.substring(0, 3);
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

        Conversation conversation = Common.messageDb.getConversationByUserId(userId, Constant.CHAT_TYPE_PRIVATE);
        boolean isExist = false;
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
        // update conversation
        conversation.setUserId(userId);
        conversation.setChatType(Constant.CHAT_TYPE_PRIVATE);
        conversation.setText(message);
        conversation.setDatetime(imMessage.getDatetime());
        conversation.setType(Constant.TYPE_STICKER_INCOME);
        conversation.setLastMsgId(imMessage.getMsgId());
        conversation.setMsgType(Constant.CON_MSG_RECEIVE);
//        conversation.setState(Constant.MESSAGE_DELIVERED);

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

        imMessage.setConversationId(conId);
        Common.messageDb.updateConversationId(imMessage);
        NotifyService.notifyHaveMessage(imMessage);
    }

    public void receiverLocation(String fullname, int broadcastId, int userId, int msgId, String latitude, String longitude, String address, long created) {
        Date date = new Date(created);
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);
        IMMessage imMessage = new IMMessage(userId, Common.userId, address, strTime, Constant.TYPE_LOCATION_INCOME,
                Constant.CHAT_TYPE_PRIVATE);
        imMessage.setFullname(fullname);
        imMessage.setMsgId(msgId);
        imMessage.setLatitude(latitude);
        imMessage.setLongitude(longitude);
        imMessage.setAddress(address);
        imMessage.setPath("");
        imMessage.setIsRead(Constant.MESSAGE_UNREAD);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setSenderId(userId);
        imMessage.setCreated(date.getTime());
        imMessage.setBroadcastId(broadcastId);

        int messageId = Common.messageDb.insertMessage(imMessage);
        imMessage.setId(messageId);

        Conversation conversation = Common.messageDb.getConversationByUserId(userId, Constant.CHAT_TYPE_PRIVATE);
        boolean isExist = false;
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
        // update conversation
        conversation.setUserId(userId);
        conversation.setText(address);
        conversation.setDatetime(strTime);
        conversation.setLastMsgId(imMessage.getMsgId());
        conversation.setMsgType(Constant.CON_MSG_RECEIVE);
        conversation.setType(Constant.TYPE_LOCATION_INCOME);
        conversation.setChatType(Constant.CHAT_TYPE_PRIVATE);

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
        imMessage.setConversationId(conId);
        Common.messageDb.updateConversationId(imMessage);
        // notify new messages
        NotifyService.notifyHaveMessage(imMessage);
    }

    public static IMMessage receiverFile(String filePath, int broadcastId, int senderId, String text, int type,
                                         String strConversation, double duration, Date date, int msgId, int length,
                                         int forwardId, String forwardName, String thumbVideo) {
        Attachment attachment = new Attachment();
        attachment.setType(Constant.ATTACHMENT_TYPE_IMAGE);
        attachment.setPath(filePath);

        SimpleDateFormat sdf = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String datetime = sdf.format(date);
        IMMessage imMessage = new IMMessage(senderId, Common.userId, text, datetime, type,
                Constant.CHAT_TYPE_PRIVATE);
//        imMessage.setAttachment(attachmentId);
        imMessage.setIsRead(Constant.MESSAGE_UNREAD);
        imMessage.setPath(filePath);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setDuration(duration);
        imMessage.setMsgId(msgId);
        imMessage.setSenderId(senderId);
        imMessage.setFileSize(length);
        imMessage.setForwardFromId(forwardId);
        imMessage.setForwardFromName(forwardName);
        imMessage.setFileUrl(filePath);
        imMessage.setCreated(date.getTime());
        imMessage.setBroadcastId(broadcastId);
//        imMessage.setThumbnailUrl(thumbVideo);
        int messageId = Common.messageDb.insertMessage(imMessage);
        imMessage.setId(messageId);

        Conversation conversation = Common.messageDb.getConversationByUserId(senderId, Constant.CHAT_TYPE_PRIVATE);
        boolean isExist = false;
        boolean isUpdate = true;
        int conId = 0;
        int totalUnread = 0;
        if (conversation != null) {
            conId = conversation.getId();
            String conTime = conversation.getDatetime();
            if (datetime.compareTo(conTime) < 0) {
                isUpdate = false;
            }
            isExist = true;
            totalUnread = conversation.getTotalUnread();
        } else {
            isExist = false;
            conversation = new Conversation();
        }
        // Save conversation
        conversation.setUserId(senderId);
        conversation.setLastMsgId(imMessage.getMsgId());
        conversation.setText(strConversation);
        conversation.setDatetime(datetime);
        conversation.setMsgType(Constant.CON_MSG_RECEIVE);
        conversation.setType(type);
        conversation.setChatType(Constant.CHAT_TYPE_PRIVATE);

        AzContact contact = UserManager.getInstance().getContactUserId(senderId);
        if (contact != null) {
            String name = contact.getName();
            conversation.setName(name);
            conversation.setAvatar(contact.getAvatar());
        }
        conversation.setShortDate(Utils.getConversationTime(datetime, Common.context));
        if (isExist) {
            Common.messageDb.updateConversation(conversation);
        } else {
            conId = Common.messageDb.insertConversation(conversation);
        }

        imMessage.setConversationId(conId);
        Common.messageDb.updateConversationId(imMessage);
        // notify
        NotifyService.notifyHaveMessage(imMessage);

        return imMessage;
    }
}
