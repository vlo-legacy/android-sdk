package com.chatsdk.network.worker.broadcast;

import com.chatsdk.R;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DateTimeUtils;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.Attachment;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.service.NotifyService;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Created by VuVan on 13/04/2016.
 */
public class HaveMessageBroadcastFromMe {

    public static void receiverMessage(String fullname, int fromId, String message, int broadcastId, int messageType, JSONArray list, int msgBroadcastId, long created) {
        // Save message to db
        int msgId = 0;
        int toId = 0;
        IMMessage imMessage = new IMMessage();
        Date date = new Date(created);
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);

        IMMessage msgBroadcast = Common.messageDb.getMessageByMsgId(msgBroadcastId);
        if (msgBroadcast != null) {
            msgBroadcast.setState(Constant.MESSAGE_SENT);
            Common.messageDb.updateMessageState(imMessage);
        } else {
            msgBroadcast = new IMMessage(Common.userId, broadcastId, message, strTime, messageType,
                    Constant.CHAT_TYPE_BROADCAST);
            msgBroadcast.setFullname(fullname);
            msgBroadcast.setMsgId(msgBroadcastId);
            msgBroadcast.setIsRead(Constant.MESSAGE_READ);
            msgBroadcast.setShortDate(DateTimeUtils.getTime(date));
            msgBroadcast.setSenderId(fromId);
            msgBroadcast.setCreated(created);
            msgBroadcast.setBroadcastId(broadcastId);

            int messageId = Common.messageDb.insertMessage(msgBroadcast);
            msgBroadcast.setId(messageId);
        }
        NotifyService.notifyHaveMessage(msgBroadcast);

        try {
            JSONObject obList;
            for (int i = 0; i < list.length(); i++) {
                obList = list.getJSONObject(i);
                msgId = obList.getInt("msgId");
                toId = obList.getInt("to");

                Conversation conversation = Common.messageDb.getConversationByUserId(toId, Constant.CHAT_TYPE_PRIVATE);
                int conId;
                if (conversation != null) {
                    imMessage = Common.messageDb.getMessageByMsgId(msgId);
                    if (imMessage != null) {
                        continue;
                    } else {
                        imMessage = new IMMessage(Common.userId, toId, message, strTime, messageType,
                                Constant.CHAT_TYPE_PRIVATE);
                        imMessage.setFullname(fullname);
                        imMessage.setMsgId(msgId);
                        imMessage.setIsRead(Constant.MESSAGE_READ);
                        imMessage.setShortDate(DateTimeUtils.getTime(date));
                        imMessage.setSenderId(fromId);
                        imMessage.setCreated(date.getTime());
                        imMessage.setBroadcastId(broadcastId);

                        int messageId = Common.messageDb.insertMessage(imMessage);
                        imMessage.setId(messageId);

                        //update conversation
                        conId = conversation.getId();
                        AzContact contact = UserManager.getInstance().getContactUserId(toId);
                        conversation.setUserId(toId);
                        conversation.setText(message);
                        conversation.setDatetime(strTime);
                        conversation.setType(Constant.TYPE_MESSAGE_SENT);
                        conversation.setChatType(Constant.CHAT_TYPE_PRIVATE);
                        conversation.setLastMsgId(imMessage.getMsgId());
                        conversation.setMsgType(Constant.CON_MSG_SEND);
                        conversation.setState(Constant.MESSAGE_SENT);
                        conversation.setLastMsgUnread(0);
                        conversation.setShortDate(Utils.getConversationTime(strTime, Common.context));

                        if (contact != null) {
                            String name = contact.getName();
                            conversation.setName(name);
                            conversation.setAvatar(contact.getAvatar());
                        }
                        Common.messageDb.updateConversation(conversation);

                        imMessage.setConversationId(conId);
                        Common.messageDb.updateConversationId(imMessage);

                        NotifyService.notifyHaveMessage(imMessage);
                    }
                }
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public static void receiveSticker(String fullname, int broadcastId, int fromId, int catId, String stickerName, int msgBroadcastId, JSONArray list, long created) {
        // Save message to db
        Date date = new Date(created);
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);
        String message = Common.context.getString(R.string.chatsdk_emotion);

        int msgId = 0;
        int toId = 0;
        IMMessage imMessage = new IMMessage();

        IMMessage msgBroadcast = Common.messageDb.getMessageByMsgId(msgBroadcastId);
        if (msgBroadcast != null) {
            msgBroadcast.setState(Constant.MESSAGE_SENT);
            Common.messageDb.updateMessageState(imMessage);
        } else {
            msgBroadcast = new IMMessage(Common.userId, broadcastId, message, strTime, Constant.TYPE_STICKER_SENT,
                    Constant.CHAT_TYPE_BROADCAST);
            msgBroadcast.setFullname(fullname);
            msgBroadcast.setMsgId(msgBroadcastId);
            msgBroadcast.setIsRead(Constant.MESSAGE_READ);
            msgBroadcast.setShortDate(DateTimeUtils.getTime(date));
            msgBroadcast.setStickerCategory(catId);
            msgBroadcast.setStickerName(stickerName);
            msgBroadcast.setSenderId(fromId);
            msgBroadcast.setCreated(date.getTime());
            msgBroadcast.setBroadcastId(broadcastId);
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
            msgBroadcast.setPath(path);
            int messageId = Common.messageDb.insertMessage(msgBroadcast);
            msgBroadcast.setId(messageId);
        }
        NotifyService.notifyHaveMessage(msgBroadcast);

        try {
            JSONObject obList;
            for (int i = 0; i < list.length(); i++) {
                obList = list.getJSONObject(i);
                msgId = obList.getInt("msgId");
                toId = obList.getInt("to");

                Conversation conversation = Common.messageDb.getConversationByUserId(toId, Constant.CHAT_TYPE_PRIVATE);
                int conId = 0;
                if (conversation != null) {
                    imMessage = Common.messageDb.getMessageByMsgId(msgId);
                    if (imMessage != null) {
                        continue;
                    } else {
                        imMessage = new IMMessage(Common.userId, toId, message, strTime, Constant.TYPE_STICKER_SENT,
                                Constant.CHAT_TYPE_PRIVATE);
                        imMessage.setFullname(fullname);
                        imMessage.setMsgId(msgId);
                        imMessage.setIsRead(Constant.MESSAGE_READ);
                        imMessage.setShortDate(DateTimeUtils.getTime(date));
                        imMessage.setStickerCategory(catId);
                        imMessage.setStickerName(stickerName);
                        imMessage.setSenderId(fromId);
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

                        // update conversation
                        conId = conversation.getId();
                        conversation.setUserId(toId);
                        conversation.setChatType(Constant.CHAT_TYPE_PRIVATE);
                        conversation.setText(message);
                        conversation.setDatetime(imMessage.getDatetime());
                        conversation.setType(Constant.TYPE_STICKER_SENT);
                        conversation.setLastMsgId(imMessage.getMsgId());
                        conversation.setMsgType(Constant.CON_MSG_SEND);
                        conversation.setState(Constant.MESSAGE_SENT);
                        conversation.setLastMsgUnread(0);

                        AzContact contact = UserManager.getInstance().getContactUserId(toId);
                        if (contact != null) {
                            String name = contact.getName();
                            conversation.setName(name);
                            conversation.setAvatar(contact.getAvatar());
                        }
                        conversation.setShortDate(Utils.getConversationTime(strTime, Common.context));
                        Common.messageDb.updateConversation(conversation);

                        imMessage.setConversationId(conId);
                        Common.messageDb.updateConversationId(imMessage);

                        NotifyService.notifyHaveMessage(imMessage);
                    }
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public static void receiverLocation(String fullname, int broadcastId, int fromId, int msgBroadcastId, String latitude, String longitude, String address, JSONArray list, long created) {
        Date date = new Date(created);
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);

        int msgId = 0;
        int toId = 0;
        IMMessage imMessage = new IMMessage();

        IMMessage msgBroadcast = Common.messageDb.getMessageByMsgId(msgBroadcastId);
        if (msgBroadcast != null) {
            msgBroadcast.setState(Constant.MESSAGE_SENT);
            Common.messageDb.updateMessageState(imMessage);
        } else {
            msgBroadcast = new IMMessage(Common.userId, broadcastId, address, strTime, Constant.TYPE_LOCATION_SENT,
                    Constant.CHAT_TYPE_BROADCAST);
            msgBroadcast.setFullname(fullname);
            msgBroadcast.setMsgId(msgBroadcastId);
            msgBroadcast.setLatitude(latitude);
            msgBroadcast.setLongitude(longitude);
            msgBroadcast.setAddress(address);
            msgBroadcast.setPath("");
            msgBroadcast.setIsRead(Constant.MESSAGE_READ);
            msgBroadcast.setShortDate(DateTimeUtils.getTime(date));
            msgBroadcast.setSenderId(fromId);
            msgBroadcast.setCreated(date.getTime());
            msgBroadcast.setBroadcastId(broadcastId);

            int messageId = Common.messageDb.insertMessage(msgBroadcast);
            msgBroadcast.setId(messageId);
        }
        NotifyService.notifyHaveMessage(msgBroadcast);

        try {
            JSONObject obList;
            for (int i = 0; i < list.length(); i++) {
                obList = list.getJSONObject(i);
                msgId = obList.getInt("msgId");
                toId = obList.getInt("to");

                Conversation conversation = Common.messageDb.getConversationByUserId(toId, Constant.CHAT_TYPE_PRIVATE);
                int conId = 0;
                if (conversation != null) {
                    imMessage = Common.messageDb.getMessageByMsgId(msgId);
                    if (imMessage != null) {
                        continue;
                    } else {
                        imMessage = new IMMessage(Common.userId, toId, address, strTime, Constant.TYPE_LOCATION_SENT,
                                Constant.CHAT_TYPE_PRIVATE);
                        imMessage.setFullname(fullname);
                        imMessage.setMsgId(msgId);
                        imMessage.setLatitude(latitude);
                        imMessage.setLongitude(longitude);
                        imMessage.setAddress(address);
                        imMessage.setPath("");
                        imMessage.setIsRead(Constant.MESSAGE_READ);
                        imMessage.setShortDate(DateTimeUtils.getTime(date));
                        imMessage.setSenderId(fromId);
                        imMessage.setCreated(date.getTime());
                        imMessage.setBroadcastId(broadcastId);

                        int messageId = Common.messageDb.insertMessage(imMessage);
                        imMessage.setId(messageId);

                        // update conversation
                        conId = conversation.getId();
                        conversation.setUserId(toId);
                        conversation.setText(address);
                        conversation.setDatetime(strTime);
                        conversation.setLastMsgId(imMessage.getMsgId());
                        conversation.setMsgType(Constant.CON_MSG_SEND);
                        conversation.setType(Constant.TYPE_LOCATION_SENT);
                        conversation.setChatType(Constant.CHAT_TYPE_PRIVATE);
                        conversation.setState(Constant.MESSAGE_SENT);
                        conversation.setLastMsgUnread(0);

                        AzContact contact = UserManager.getInstance().getContactUserId(toId);
                        if (contact != null) {
                            String name = contact.getName();
                            conversation.setName(name);
                            conversation.setAvatar(contact.getAvatar());
                        }
                        conversation.setShortDate(Utils.getConversationTime(strTime, Common.context));
                        Common.messageDb.updateConversation(conversation);
                        imMessage.setConversationId(conId);
                        Common.messageDb.updateConversationId(imMessage);

                        // notify new messages
                        NotifyService.notifyHaveMessage(imMessage);
                    }
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();

        }
    }

    public static void receiverFile(String filePath, int broadcastId, int userId, String text, int type,
                                    String strConversation, double duration, Date date, int msgBroadcastId, int length,
                                    int forwardId, String forwardName, String thumbVideo, JSONArray list) {
        Attachment attachment = new Attachment();
        attachment.setType(Constant.ATTACHMENT_TYPE_IMAGE);
        attachment.setPath(filePath);

        SimpleDateFormat sdf = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String datetime = sdf.format(date);

        int msgId = 0;
        int toId = 0;
        IMMessage imMessage = new IMMessage();

        IMMessage msgBroadcast = Common.messageDb.getMessageByMsgId(msgBroadcastId);
        if (msgBroadcast != null) {
            msgBroadcast.setState(Constant.MESSAGE_SENT);
            Common.messageDb.updateMessageState(imMessage);
        } else {
            msgBroadcast = new IMMessage(Common.userId, broadcastId, text, datetime, type,
                    Constant.CHAT_TYPE_BROADCAST);
            msgBroadcast.setIsRead(Constant.MESSAGE_READ);
            msgBroadcast.setPath(filePath);
            msgBroadcast.setShortDate(DateTimeUtils.getTime(date));
            msgBroadcast.setDuration(duration);
            msgBroadcast.setMsgId(msgBroadcastId);
            msgBroadcast.setSenderId(userId);
            msgBroadcast.setFileSize(length);
            msgBroadcast.setForwardFromId(forwardId);
            msgBroadcast.setForwardFromName(forwardName);
            msgBroadcast.setFileUrl(filePath);
            msgBroadcast.setCreated(date.getTime());
            msgBroadcast.setBroadcastId(broadcastId);
            int messageId = Common.messageDb.insertMessage(msgBroadcast);
            msgBroadcast.setId(messageId);
        }
        NotifyService.notifyHaveMessage(msgBroadcast);

        try {
            JSONObject obList;
            for (int i = 0; i < list.length(); i++) {
                obList = list.getJSONObject(i);
                msgId = obList.getInt("msgId");
                toId = obList.getInt("to");

                Conversation conversation = Common.messageDb.getConversationByUserId(toId, Constant.CHAT_TYPE_PRIVATE);
                int conId = 0;
                if (conversation != null) {
                    imMessage = Common.messageDb.getMessageByMsgId(msgId);
                    if (imMessage != null) {
                        continue;
                    } else {
                        imMessage = new IMMessage(Common.userId, toId, text, datetime, type, Constant.CHAT_TYPE_PRIVATE);
                        imMessage.setIsRead(Constant.MESSAGE_READ);
                        imMessage.setPath(filePath);
                        imMessage.setShortDate(DateTimeUtils.getTime(date));
                        imMessage.setDuration(duration);
                        imMessage.setMsgId(msgId);
                        imMessage.setSenderId(userId);
                        imMessage.setFileSize(length);
                        imMessage.setForwardFromId(forwardId);
                        imMessage.setForwardFromName(forwardName);
                        imMessage.setFileUrl(filePath);
                        imMessage.setCreated(date.getTime());
                        imMessage.setBroadcastId(broadcastId);
                        //        imMessage.setThumbnailUrl(thumbVideo);
                        int messageId = Common.messageDb.insertMessage(imMessage);
                        imMessage.setId(messageId);

                        // Save conversation
                        conId = conversation.getId();
                        conversation.setUserId(toId);
                        conversation.setLastMsgId(imMessage.getMsgId());
                        conversation.setText(strConversation);
                        conversation.setDatetime(datetime);
                        conversation.setMsgType(Constant.CON_MSG_SEND);
                        conversation.setType(type);
                        conversation.setChatType(Constant.CHAT_TYPE_PRIVATE);
                        conversation.setState(Constant.MESSAGE_SENT);
                        conversation.setLastMsgUnread(0);

                        AzContact contact = UserManager.getInstance().getContactUserId(toId);
                        if (contact != null) {
                            String name = contact.getName();
                            conversation.setName(name);
                            conversation.setAvatar(contact.getAvatar());
                        }
                        conversation.setShortDate(Utils.getConversationTime(datetime, Common.context));
                        Common.messageDb.updateConversation(conversation);

                        imMessage.setConversationId(conId);
                        Common.messageDb.updateConversationId(imMessage);

                        NotifyService.notifyHaveMessage(imMessage);
                    }
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();

        }
    }
}
