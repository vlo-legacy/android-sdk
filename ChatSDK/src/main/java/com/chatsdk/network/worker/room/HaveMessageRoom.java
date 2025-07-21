package com.chatsdk.network.worker.room;

import com.chatsdk.R;
import com.chatsdk.activity.ChatRoomActivity;
import com.chatsdk.business.RoomManager;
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

import org.json.JSONObject;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Created by VuVan on 13/04/2016.
 */
public class HaveMessageRoom extends ProcessorBase {
    @Override
    public void process(Packet packet) {
//        DATA={"fullname":"luan3","message":{"text":"message room for test100"},"userId":36497,"room":2,"username":"luan3"}

        try {
            packet.decodeJson();
            String msg;
            int userId;
            int roomId;
            int type = 0;
            int msgId = RoomManager.getInstance().getTmpMessageId();
            String url = null;
            double duration = 0;
            int forwardId = 0;
            String forwardName = "";
            String fullname = "";

            JSONObject jsonObject = (JSONObject) packet.getField("message");
            type = jsonObject.getInt("type");
            userId = packet.getFieldInt("userId");
            roomId = packet.getFieldInt("room");
            fullname = packet.getFieldString("fullname");

            if (userId > 0) {
                AzContact user = UserManager.getInstance().getContactUserId(userId);
                if (user == null) {
                    WaitForUserInfoPacket.put(userId, packet);
                    return;
                }
            }

            switch (type) {
                case Constant.TYPE_GROUP_MESSAGE: {
                    msg = jsonObject.getString(Constant.TEXT);
                    receiverMessage(fullname, userId, msg, roomId, Constant.TYPE_MESSAGE_INCOME, msgId);
                }
                break;
                case Constant.TYPE_GROUP_IMAGE: {
                    url = jsonObject.getString("url");
                    String text = Common.context.getString(R.string.chatsdk_photo_message);
                    receiverFile(url, roomId, userId, text,
                            Constant.TYPE_PICTURE_URL, text, duration, new Date(), msgId, 0, forwardId, forwardName, null);
                }
                break;
                //    Service=HAVE_MESSAGE_ROOM | DATA={"fullname":"name_1024","message":{"duration":2,
                // "fileName":"00:02","type":2,"fileLength":0},"userId":36517,"room":7,"username":36517}
                case Constant.TYPE_GROUP_VOICE: {
                    url = jsonObject.getString("url");
                    duration = jsonObject.getDouble("duration");
                    String text = Utils.getCallTime((long) duration * 1000);
                    String strMsg = Common.context.getString(R.string.chatsdk_voice_msg);
                    receiverFile(url, roomId, userId, text,
                            Constant.TYPE_AUDIO_URL, strMsg, duration, new Date(), msgId, 0, forwardId, forwardName, null);
                }
                break;
                //Service=HAVE_MESSAGE_ROOM | DATA={"fullname":"name_1024","message":{"imgName":"003.png",
                // "catId":1,"url":"http://chatsdk.com/api/public_html/sticker/1/003.png"},"userId":36517,"room":7,"username":36517}
                case Constant.TYPE_GROUP_STICKER: {
                    String name = jsonObject.getString("imgName");
                    int catId = jsonObject.getInt("catId");
                    receiveSticker(fullname, roomId, userId, catId, name, msgId);
                }
                break;
                case Constant.TYPE_GROUP_LOCATION: {
                    String address = jsonObject.getString("addr");
                    String latitude = jsonObject.getString("latt");
                    String longitude = jsonObject.getString("long");
                    receiverLocation(fullname, roomId, userId, msgId, latitude, longitude, address);
                }
                break;

//                Service=HAVE_MESSAGE_ROOM | DATA={"fullname":"AZStack","message":{"duration":0,"fileName":"","msgId":7,"type":9,"url":"http://chatsdk.com/api/public_html/file_upload/7_36493_v_20160420_140149.mp4","fileLength":1116},"userId":36493,"room":8,"username":36493}
                case Constant.TYPE_GROUP_VIDEO:
//                {
//                    url = jsonObject.getString("url");
//                    int videoLenght = jsonObject.getInt("fileLength");
//                    String textMessage = jsonObject.getString("fileName");
//                    String textConversation = jsonObject.getString("fileName");
//                    String thumbVideo = jsonObject.getString("thumbnailUrl");
//                    receiverFile(url, roomId, userId, textMessage,
//                            Constant.TYPE_VIDEO_INCOME, textConversation, duration, new Date(), msgId, videoLenght,
//                            forwardId, forwardName, thumbVideo);
//                }
//                break;

                //HAVE_MESSAGE_ROOM | DATA={"fullname":"Nguyen A","message":{"fileName":"ios_file_img.jpg","width":960,"msgId":111101813,"type":1,"fileLength":0,"url":"http://chatsdk.com/api/public_html/file_upload/111101813_36206_ios_file_img.jpg","height":1280,"thumbnailUrl":""},"userId":36206,"room":7,"username":36206}
                case Constant.TYPE_GROUP_FILE: {
                    url = jsonObject.getString("url");
                    int fileLenght = jsonObject.getInt("fileLength");
                    String textMessage = jsonObject.getString("fileName");
                    String textConversation = jsonObject.getString("fileName");
                    receiverFile(url, roomId, userId, textMessage,
                            Constant.TYPE_FILE_INCOME, textConversation, duration, new Date(), msgId, fileLenght,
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

    public static void addToList(IMMessage imMessage) {
        if (ChatRoomActivity.lstMessages.size() == 0) {
            ChatRoomActivity.lstMessages.add(imMessage);
            ChatRoomActivity.lstMessages = Utils.addSectionHeader(ChatRoomActivity.lstMessages, 0);
        } else {
            if (imMessage.getCreated() >= ChatRoomActivity.lstMessages.get(ChatRoomActivity.lstMessages.size() - 1).getCreated()) {
                ChatRoomActivity.lstMessages.add(imMessage);
            } else {
                int j = ChatRoomActivity.lstMessages.size() - 1;
                while (ChatRoomActivity.lstMessages.get(j).getCreated() > imMessage.getCreated()) {
                    j--;
                }
                ChatRoomActivity.lstMessages.add(j + 1, imMessage);
            }
        }
    }

    public static void receiverMessage(String fullname, int sendId, String message, int roomId, int messageType, int msgId) {
        // Save message to db
        Date date = new Date();
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);
        IMMessage imMessage = new IMMessage(roomId, Common.userId, message, strTime, messageType,
                Constant.CHAT_TYPE_ROOM);
        imMessage.setFullname(fullname);
        imMessage.setMsgId(msgId);
        imMessage.setIsRead(Constant.MESSAGE_READ);
        imMessage.setState(Constant.MESSAGE_DELIVERED);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setSenderId(sendId);
        imMessage.setCreated(date.getTime());
        addToList(imMessage);

        if (ChatRoomActivity.lstMessages.size() > 0) { // check if 2 last message have
            // different date
            IMMessage message0 = ChatRoomActivity.lstMessages.get(ChatRoomActivity.lstMessages.size() - 1);
            IMMessage message1 = ChatRoomActivity.lstMessages.get(ChatRoomActivity.lstMessages.size() - 2);
            String datetime0 = message0.getDatetime();
            String datetime1 = message1.getDatetime();
            if (!(DateTimeUtils.isSameDay(datetime0, datetime1))) {
                ChatRoomActivity.lstMessages = Utils.addSectionHeader(ChatRoomActivity.lstMessages, 0);
            }
        }

        //update conversation
        Conversation conversation = RoomManager.getInstance().conversation;
        conversation.setUserId(imMessage.getToUserId());
        conversation.setText(message);
        conversation.setDatetime(strTime);
        conversation.setType(Constant.TYPE_MESSAGE_INCOME);
        conversation.setChatType(Constant.CHAT_TYPE_ROOM);
        conversation.setLastMsgId(imMessage.getMsgId());
        conversation.setMsgType(Constant.CON_MSG_SEND);
        conversation.setShortDate(Utils.getConversationTime(strTime, Common.context));
        conversation.setName(RoomManager.getInstance().getCurrentRoom().getRoomName());
        conversation.setAvatar(RoomManager.getInstance().getCurrentRoom().getAvatar());

        NotifyService.notifyHaveMessage(imMessage);
    }

    public static void receiveSticker(String fullname, int roomId, int userId, int catId, String stickerName, int msgId) {
        // Save message to db
        Date date = new Date();
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);
        String message = Common.context.getString(R.string.chatsdk_emotion);

        IMMessage imMessage = new IMMessage(roomId, Common.userId, message, strTime, Constant.TYPE_STICKER_INCOME,
                Constant.CHAT_TYPE_ROOM);
        imMessage.setFullname(fullname);
        imMessage.setMsgId(msgId);
        imMessage.setState(Constant.MESSAGE_DELIVERED);
        imMessage.setIsRead(Constant.MESSAGE_READ);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setStickerCategory(catId);
        imMessage.setStickerName(stickerName);
        imMessage.setSenderId(userId);
        imMessage.setCreated(date.getTime());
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
        addToList(imMessage);

        // update conversation
        Conversation conversation = RoomManager.getInstance().conversation;
        conversation.setUserId(roomId);
        conversation.setChatType(Constant.CHAT_TYPE_ROOM);
        conversation.setText(message);
        conversation.setDatetime(imMessage.getDatetime());
        conversation.setType(Constant.TYPE_STICKER_INCOME);
        conversation.setLastMsgId(imMessage.getMsgId());
        conversation.setMsgType(Constant.CON_MSG_RECEIVE);
        conversation.setShortDate(Utils.getConversationTime(imMessage.getDatetime(), Common.context));
        conversation.setState(Constant.MESSAGE_DELIVERED);

        NotifyService.notifyHaveMessage(imMessage);
    }

    //    Service=HAVE_MESSAGE_ROOM | DATA={"fullname":"name_1024","message":{"latt":21.0298188,"type":4,"addr":"Lat: 21.03-Long: 105.79","long":105.7884873},"userId":36517,"room":7,"username":36517}
    public void receiverLocation(String fullname, int roomId, int userId, int msgId, String latitude, String longitude, String address) {
        Date date = new Date();
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);
        IMMessage imMessage = new IMMessage(roomId, Common.userId, address, strTime, Constant.TYPE_LOCATION_INCOME,
                Constant.CHAT_TYPE_ROOM);
        imMessage.setFullname(fullname);
        imMessage.setMsgId(msgId);
        imMessage.setLatitude(latitude);
        imMessage.setLongitude(longitude);
        imMessage.setAddress(address);
        imMessage.setPath("");
        imMessage.setIsRead(Constant.MESSAGE_READ);
        imMessage.setState(Constant.MESSAGE_DELIVERED);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setSenderId(userId);
        imMessage.setCreated(date.getTime());

        addToList(imMessage);

        // update conversation
        Conversation conversation = RoomManager.getInstance().conversation;
        conversation.setUserId(roomId);
        conversation.setText(address);
        conversation.setDatetime(strTime);
        conversation.setLastMsgId(imMessage.getMsgId());
        conversation.setMsgType(Constant.CON_MSG_RECEIVE);
        conversation.setType(Constant.TYPE_LOCATION_INCOME);
        conversation.setChatType(Constant.CHAT_TYPE_ROOM);

        // notify new messages
        NotifyService.notifyHaveMessage(imMessage);
    }

    public static IMMessage receiverFile(String filePath, int roomId, int senderId, String text, int type,
                                         String strConversation, double duration, Date date, int msgId, int length,
                                         int forwardId, String forwardName, String thumbVideo) {
        Attachment attachment = new Attachment();
        attachment.setType(Constant.ATTACHMENT_TYPE_IMAGE);
        attachment.setPath(filePath);

        SimpleDateFormat sdf = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String datetime = sdf.format(date);
        IMMessage imMessage = new IMMessage(roomId, Common.userId, text, datetime, type,
                Constant.CHAT_TYPE_ROOM);
//        imMessage.setAttachment(attachmentId);
        imMessage.setIsRead(Constant.MESSAGE_READ);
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
//        imMessage.setThumbnailUrl(thumbVideo);
        addToList(imMessage);

        // Save conversation
        Conversation conversation = RoomManager.getInstance().conversation;
        conversation.setUserId(roomId);
        conversation.setLastMsgId(imMessage.getMsgId());
        conversation.setText(strConversation);
        conversation.setDatetime(datetime);
        conversation.setMsgType(Constant.CON_MSG_RECEIVE);
        conversation.setType(type);
        conversation.setChatType(Constant.CHAT_TYPE_ROOM);

        // notify
        NotifyService.notifyHaveMessage(imMessage);

        return imMessage;
    }
}
