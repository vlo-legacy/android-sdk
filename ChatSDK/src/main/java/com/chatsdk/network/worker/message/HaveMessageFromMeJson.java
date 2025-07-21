package com.chatsdk.network.worker.message;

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
import com.chatsdk.network.worker.ListConversation;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.network.worker.broadcast.HaveMessageBroadcastFromMe;
import com.chatsdk.service.NotifyService;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * MESSAGE_FROM_ME_JSON | DATA={"to":35649,"id":55130857,"imgName":"005.png","created":1449716317913,"catId":1,"group":21, "from":31854,"url":"http://chatsdk.com/api/public_html/sticker/1/005.png"}
 * MESSAGE_FROM_ME_JSON | DATA={"r":0,"serviceType":171,"type":1,"chatId":31854,"lastTimeCreated":1450680912899}//delete 11
 * MESSAGE_FROM_ME_JSON | DATA={"r":0,"serviceType":171,"type":2,"chatId":57,"lastTimeCreated":1450509180697}//delete group
 * MESSAGE_FROM_ME_JSON | DATA={"r":0,"msgId":55824451,"senderId":35668,"serviceType":168,"type":3,"chatId":76,"modified":1450682052170}//delete tin nhan
 * MESSAGE_FROM_ME_JSON | DATA={"broadcast":1002,"msg":"test chat broadcast message: 1462521319","serviceType":155,"fromFullname":"huy11","created":1462521319130,"msgId":1462521318,"from":36502,"to":36503,"type":0}
 * MESSAGE_FROM_ME_JSON | DATA={"serviceType":155,"msgObject":{"broadcast":1213,"msg":"AAAAAAAAAAAAAAAAA","fromFullname":"Trần Ngọc Tân","created":1469499150614,"msgId":1469498095,"from":86466,"to":86473,"type":0},"list":[{"msgId":1469498096,"to":86775},{"msgId":1469498097,"to":86473}],"done":1}
 */
public class HaveMessageFromMeJson extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        packet.decodeJson();

        try {
            int serviceType = packet.optFieldInt("serviceType", 0);
            if (serviceType == 155) {
                String msg;
                int broadcastId;
                int type = 0;
                int msgBroadcastId = 0;
                String url = null;
                double duration = 0;
                int forwardId = 0;
                String forwardName = "";
                String fullname = "";
                long created = 0;
                String width = "", height = "";
                int fromId = 0;
                int toId = 0;

//                width = packet.optFieldString("width", "");
//                height = packet.optFieldString("height", "");
                JSONObject msgObject = (JSONObject) packet.getField("msgObject");
                broadcastId = msgObject.optInt("broadcast");
                fullname = msgObject.getString("fromFullname");
                created = msgObject.getLong("created");
                fromId = msgObject.getInt("from");
                toId = msgObject.getInt("to");
                type = msgObject.getInt("type");
                msgBroadcastId = msgObject.getInt("msgId");

                JSONArray list = (JSONArray) packet.getField("list");

                if (fromId > 0) {
                    AzContact user = UserManager.getInstance().getContactUserId(fromId);
                    if (user == null) {
                        WaitForUserInfoPacket.put(fromId, packet);
                        return;
                    }
                }

                switch (type) {
                    case Constant.TYPE_GROUP_MESSAGE: {
                        msg = msgObject.getString(Constant.ChatGroup.Data.GROUP_MSG);
                        HaveMessageBroadcastFromMe.receiverMessage(fullname, fromId, msg, broadcastId, Constant.TYPE_MESSAGE_SENT, list, msgBroadcastId, created);
                    }
                    break;
                    case Constant.TYPE_GROUP_IMAGE: {
                        url = msgObject.getString("url");
                        String text = Common.context.getString(R.string.chatsdk_photo_message);
                        HaveMessageBroadcastFromMe.receiverFile(url, broadcastId, fromId, text,
                                Constant.TYPE_PICTURE_URL, text, duration, new Date(created), msgBroadcastId,
                                0, forwardId, forwardName, null, list);
                    }
                    break;
                    case Constant.TYPE_GROUP_VOICE: {
                        url = msgObject.getString("url");
                        duration = msgObject.getLong("duration");
                        String text = Utils.getCallTime((long) duration * 1000);
                        String strMsg = Common.context.getString(R.string.chatsdk_voice_msg);
                        HaveMessageBroadcastFromMe.receiverFile(url, broadcastId, fromId, text,
                                Constant.TYPE_AUDIO_URL, strMsg, duration, new Date(created), msgBroadcastId,
                                0, forwardId, forwardName, null, list);
                    }
                    break;
                    case Constant.TYPE_GROUP_STICKER: {
                        String name = msgObject.getString("imgName");
                        int catId = msgObject.getInt("catId");
                        HaveMessageBroadcastFromMe.receiveSticker(fullname, broadcastId, fromId, catId, name, msgBroadcastId, list, created);
                    }
                    break;
                    case Constant.TYPE_GROUP_LOCATION: {
                        String address = msgObject.getString("addr");
                        String latitude = msgObject.getString("lat");
                        String longitude = msgObject.getString("long");
                        HaveMessageBroadcastFromMe.receiverLocation(fullname, broadcastId, fromId, msgBroadcastId, latitude, longitude, address, list, created);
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
                        url = msgObject.getString("url");
                        int fileLenght = msgObject.getInt("fileLength");
                        String textMessage = msgObject.getString("fileName");
                        String textConversation = msgObject.getString("fileName");
                        HaveMessageBroadcastFromMe.receiverFile(url, broadcastId, fromId, textMessage,
                                Constant.TYPE_FILE_INCOME, textConversation, duration, new Date(created), msgBroadcastId, fileLenght,
                                forwardId, forwardName, null, list);
                    }
                    break;
                    default:
                        break;
                }
            } else {
                if (serviceType == 171) {//delete conversation
                    int chatId = packet.getFieldInt("chatId");
                    long lastTimeCreated = (long) packet.getField("lastTimeCreated");
                    Common.messageDb.deleteMessagesConversation(chatId, lastTimeCreated);
                    int chatType = packet.getFieldInt("type");
                    chatType = ListConversation.getChatType(chatType);

                    NotifyService.deleteConversation(chatId, chatType);
                    return;
                } else if (serviceType == 168) {
                    int chatId = packet.getFieldInt("chatId");
                    int msgId = packet.getFieldInt("msgId");
                    Common.messageDb.deleteMessageByMsgId(chatId, msgId);

                    NotifyService.notifyDeleteMessageFromMe(msgId);
                    return;
                }

                int msgId = packet.getFieldInt("id");
                int toUserId = packet.getFieldInt("to");
                long created = (Long) packet.getField("created");
                if (Common.messageDb.isMessageExist(String.valueOf(msgId), String.valueOf(toUserId))) {
                    return;
                }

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

                AzContact contact = UserManager.getInstance().getContactUserId(toUserId);
                if (contact != null) {
                    // synchronized (Common.lock) {
                    int type = packet.optFieldInt("type", 0);// 1=photo;2=audio;3=video
                    String url = packet.optFieldString("url", null);
                    String fileName = packet.optFieldString("fileName", "");
//                String thumbVideo = packet.optFieldString("thumbnailUrl", "");
                    int fileLength = packet.optFieldInt("fileLength", 0);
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
                    String imgName = packet.optFieldString("imgName", null);//sticker
                    int catId = packet.optFieldInt("catId", 0);//sticker
                    String width = packet.optFieldString("width", "");
                    String height = packet.optFieldString("height", "");

                    if (catId > 0) {
                        msgType = Constant.TYPE_STICKER_SENT;
                        text = Common.context.getString(R.string.chatsdk_sticker);
                        strMsg = Common.context.getString(R.string.chatsdk_sticker);
                    } else if (type == 1) {
                        msgType = Constant.TYPE_PICTURE_SENT;
                        text = Common.context.getString(R.string.chatsdk_photo_message);
                        strMsg = Common.context.getString(R.string.chatsdk_photo_message);
                    } else if (type == 2) {
                        msgType = Constant.TYPE_AUDIO_SENT;
                        text = Utils.getCallTime((long) duration * 1000);
                        strMsg = Common.context.getString(R.string.chatsdk_voice_msg);
                    } else if (type == 8 || type == 9) {
                        msgType = Constant.TYPE_FILE_SENT;
                        text = fileName;
                        strMsg = fileName;
                    } else if (type == 9) {
                        msgType = Constant.TYPE_VIDEO_SEND;
                        text = fileName;
                        strMsg = fileName;
                    }

                    if (catId > 0)
                        MessageSticker.receiveStickerFromMe(msgId, toUserId, catId, imgName, new Date(created));
                    else {
                        saveFileMessageFromMe(url, toUserId, text, msgType, strMsg, duration, date, msgId, fileLength,
                                forwardId, forwardName, width, height, null);
                    }
                } else {
                    WaitForUserInfoPacket.put(toUserId, packet);
                }

                //set tat ca msg read
                Common.messageDb.updateAllMessagesRead(toUserId);
            }
        } catch (JSONException ex) {
            ex.printStackTrace();
        }
    }

    public static void saveFileMessageFromMe(String filePath, int to, String text, int type, String strConversation,
                                             double duration, Date date, int msgId, int length, int forwardId,
                                             String forwardName, String width, String height, String thumbVideo) {
        Attachment attachment = new Attachment();
        attachment.setType(Constant.ATTACHMENT_TYPE_IMAGE);
        attachment.setPath(filePath);
//        if(thumbVideo != null && thumbVideo.length() > 0){
//            attachment.setThumbVideo(thumbVideo);
//        }
        int attachmentId = Common.messageDb.saveAttachment(attachment);

        SimpleDateFormat sdf = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String datetime = sdf.format(date);
        IMMessage imMessage = new IMMessage(Common.userId, to, text, datetime, type, Constant.CHAT_TYPE_PRIVATE);
        imMessage.setAttachment(attachmentId);
        imMessage.setIsRead(Constant.MESSAGE_READ);
        imMessage.setPath(filePath);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setDuration(duration);
        imMessage.setMsgId(msgId);
        imMessage.setFileSize(length);
        imMessage.setState(Constant.MESSAGE_SENDING);
        imMessage.setForwardFromId(forwardId);
        imMessage.setForwardFromName(forwardName);
        imMessage.setFileUrl(filePath);
        imMessage.setSenderId(Common.userId);
        imMessage.setLatitude(width);
        imMessage.setLongitude(height);
//        imMessage.setThumbnailUrl(thumbVideo);
//        imMessage.setThumbnail(thumbVideo);
        // Save message
        int messageId = Common.messageDb.insertMessage(imMessage);
        imMessage.setId(messageId);
        attachment.setMessageId(messageId);
        Common.messageDb.updateMessageId(attachment);

        // Save conversation
        int conId = 0;
        Conversation conversation = Common.messageDb.getConversationByUserId(to, Constant.CHAT_TYPE_PRIVATE);
        boolean isExist = false;
        if (conversation != null) {
            isExist = true;
            conId = conversation.getId();
        } else {
            isExist = false;
            conversation = new Conversation();
        }
        AzContact contact = UserManager.getInstance().getContactUserId(to);
        conversation.setUserId(to);
        conversation.setLastMsgId(imMessage.getMsgId());
        conversation.setText(strConversation);
        conversation.setDatetime(datetime);
        conversation.setMsgType(Constant.CON_MSG_SEND);
        conversation.setType(type);
        conversation.setChatType(Constant.CHAT_TYPE_PRIVATE);
        conversation.setTotalUnread(0);
        conversation.setLastMsgUnread(0);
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
        NotifyService.notifyHaveMessageFromMe(imMessage);
        //ban broad cast update list file
        NotifyService.notifyAddNewFile(imMessage);
    }
}
