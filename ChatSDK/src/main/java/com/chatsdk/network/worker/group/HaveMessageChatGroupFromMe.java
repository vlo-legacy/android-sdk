package com.chatsdk.network.worker.group;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.ChatSdkConversation;
import com.chatsdk.ChatSdkMessage;
import com.chatsdk.R;
import com.chatsdk.business.GroupManager;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DateTimeUtils;
import com.chatsdk.common.Utils;
import com.chatsdk.common.WaitForUserInfoPacket;
import com.chatsdk.database.model.Attachment;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.Group;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

import org.json.JSONException;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * DATA={"created":1449731729849,"msgId":55148142,"from":31854,"group":58,"type":0,"msg":"bdbd"}
 * MESSAGE_GROUP_FROM_ME | DATA={"time":1450753917,"created":1450753917836,"msgId":56170339,"from":35649,"serviceType":146,"type":0,"group":58,"msg":"uuu"}
 * //change name group
 * MESSAGE_GROUP_FROM_ME | DATA={"serviceType":152,"created":1463974098865,"groupAvatar":"","name":"PES TEAM AZ","msgId":1463971102,"from":86466,"group":75}
 */
public class HaveMessageChatGroupFromMe extends ProcessorBase {
    @Override
    public void process(Packet packet) {
        // Các thành viên trong nhóm sẽ nhận được:
        // HAVE_MESSAGE_CHAT_GROUP |
        // DATA={"msgId":3,"from":1,"group":9,"msg":"Hello group!!!!"}

        if (packet.getLength() <= 8) {
            return;
        }
        packet.decodeJson();
        int groupId = 0;
        int msgId = 0;
        int fromUserId = 0;
        int type = 0;
        String msg = null;
        String url = null;
        double duration = 0;
        long created = 0;
        String width = "", height = "";
        int serviceType = 0;
        try {
            width = packet.optFieldString("width", "");
            height = packet.optFieldString("height", "");
            fromUserId = packet.getFieldInt(Constant.ChatGroup.Data.GROUP_FROM);
            msgId = packet.getFieldInt(Constant.ChatGroup.Data.GROUP_MSG_ID);
            groupId = packet.getFieldInt(Constant.ChatGroup.Data.GROUP_ID);
            type = packet.optFieldInt("type", 0);
            serviceType = packet.optFieldInt("serviceType", 0);
            created = (Long) packet.getField("created");
        } catch (JSONException e) {
            e.printStackTrace();
        }

        // Neu chua co group thi lay thong tin
        // Cho` cho den khi co thong tin group thi moi put tin nhan
        // dau tien check de lay groupinfo truoc da
        if (!MakeChatGroupNotification.checkAndGetGroupInfo(groupId, packet))
            return;

        // check xem thang from co khong
        Group groupCheck = GroupManager.getInstance().getGroupOrMakeNewById(groupId);
        AzContact fromUser = UserManager.getInstance().getContactUserId(fromUserId);
        if (fromUser == null) {
            groupCheck.putUserId(fromUserId);
            WaitForUserInfoPacket.put(fromUserId, packet);
            return;
        } else {
            groupCheck.removeUserId(fromUserId);
        }

        // check xem co thang forwardid khong
        // check forward
        int forwardId = 0;
        String forwardName = "";
        try {
            forwardId = packet.getFieldInt("msgSenderId");
            AzContact forwardContact = UserManager.getInstance().getContactUserId(forwardId);
            if (forwardContact == null)
                forwardContact = UserManager.getInstance().getContactUserId(forwardId);

            if (forwardContact == null) {
                WaitForUserInfoPacket.put(forwardId, packet);
            } else {
                forwardName = forwardContact.getName();
            }
        } catch (Exception e) {
        }

        // check group da san sang chua
        if (!MakeChatGroupNotification.checkGroupReady(groupId, packet))
            return;

        if (Common.messageDb.isMessageExist(String.valueOf(msgId), String.valueOf(groupId))) {
            return;
        }

        try {
            if (serviceType == ServiceType.HAVE_MESSAGE_CHAT_GROUP.getValue()) {
                switch (type) {
                    case Constant.TYPE_GROUP_MESSAGE: {
                        msg = packet.getFieldString(Constant.ChatGroup.Data.GROUP_MSG);
                        receiverMessage(msg, msgId, groupId, fromUserId, Constant.TYPE_MESSAGE_SENT, created);
                    }
                    break;
                    case Constant.TYPE_GROUP_IMAGE: {
                        url = packet.getFieldString("url");
                        String text = Common.context.getString(R.string.chatsdk_photo_message);
                        IMMessage imMessage = saveFileMessageGroupFromMe(url, groupId, fromUserId, text,
                                Constant.TYPE_PICTURE_URL, text, duration, new Date(created), msgId, 0,
                                forwardId, forwardName, width, height, null);
                        // Utils.sendFileReport(msgId, fromUserId);
                        Common.mSendPacketBusiness.responseMessageGroup(imMessage);
                    }
                    break;
                    case Constant.TYPE_GROUP_VOICE: {
                        url = packet.getFieldString("url");
                        duration = packet.optFieldDouble("duration", 0d);
                        String text = Utils.getCallTime((long) duration * 1000);
                        String strMsg = Common.context.getString(R.string.chatsdk_voice_msg);
                        IMMessage imMessage = saveFileMessageGroupFromMe(url, groupId, fromUserId, text,
                                Constant.TYPE_AUDIO_URL, strMsg, duration, new Date(created), msgId, 0, forwardId, forwardName, width, height, null);
                        // Utils.sendFileReport(msgId, fromUserId);
                        Common.mSendPacketBusiness.responseMessageGroup(imMessage);
                    }
                    break;
                    case Constant.TYPE_GROUP_STICKER: {
                        String name = packet.getFieldString("imgName");
                        int catId = packet.getFieldInt("catId");
                        receiveSticker(msgId, groupId, fromUserId, catId, name, created);
                    }
                    break;
                    case Constant.TYPE_GROUP_LOCATION: {
                        String address = packet.getFieldString("addr");
                        String latitude = packet.getFieldString("lat");
                        String longitude = packet.getFieldString("long");
                        receiverLocation(msgId, groupId, fromUserId, latitude, longitude, address, created);
                    }
                    break;
                    case Constant.TYPE_GROUP_VIDEO:
                    case Constant.TYPE_GROUP_FILE: {
                        url = packet.getFieldString("url");

                        int fileLenght = packet.getFieldInt("fileLength");
                        String textMessage = packet.getFieldString("fileName");
                        String textConversation = packet.getFieldString("fileName");
                        IMMessage imMessage = saveFileMessageGroupFromMe(url, groupId, fromUserId, textMessage,
                                Constant.TYPE_FILE_SENT, textConversation, duration, new Date(created), msgId, fileLenght,
                                forwardId, forwardName, width, height, null);
                        // Utils.sendFileReport(msgId, fromUserId);
                        Common.mSendPacketBusiness.responseMessageGroup(imMessage);
                    }
                    break;
                    default:
                        break;
                }
            }

            Common.messageDb.updateAllMessagesRead(groupId);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    // trong chat group: fromId = getGroupIdOfSupport, userId = user send msg
    public static void receiverMessage(String message, int msgId, int toId, int userId, int messageType, long created) {
        // Save message to db
        Date date = new Date(created);
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);
        IMMessage imMessage = new IMMessage(Common.userId, toId, message, strTime, messageType,
                Constant.CHAT_TYPE_GROUP);
        imMessage.setMsgId(msgId);
        imMessage.setIsRead(Constant.MESSAGE_READ);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setSenderId(userId);
        imMessage.setState(Constant.MESSAGE_SENT);
        imMessage.setCreated(created);

        int messageId = Common.messageDb.insertMessage(imMessage);
        imMessage.setId(messageId);
        // Save conversation
        Conversation conversation = Common.messageDb.getConversationByUserId(toId, Constant.CHAT_TYPE_GROUP);
        boolean isExist = false;
        boolean isUpdate = true;
        int conId = 0;
        if (conversation != null) {
            isExist = true;
        } else {
            isExist = false;
            conversation = new Conversation();
        }
        if (isUpdate) {
            conversation.setUserId(toId);
            AzContact contact = UserManager.getInstance().getContactUserId(Common.userId);
            String strConversation = "";
            if (contact != null)
                strConversation = contact.getName() + ": " + imMessage.getText();

            conversation.setText(strConversation);
            conversation.setDatetime(strTime);
            conversation.setLastMsgId(msgId);
            conversation.setMsgType(Constant.CON_MSG_SEND);
            conversation.setType(messageType);
            conversation.setChatType(Constant.CHAT_TYPE_GROUP);
            conversation.setTotalUnread(0);
            conversation.setState(Constant.MESSAGE_SENT);
            conversation.setLastMsgUnread(0);
            Group group = Common.userDb.getGroupByGroupId(toId);
            if (group != null && group.getGroupName() != null) {
                String name = group.getGroupName();
                conversation.setName(name);
                conversation.setAvatar(group.getAvatarSmall());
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
        if (ChatSdkClient.getInstance().getChatSdkMessageListener() != null) {
            ChatSdkMessage chatSdkMessage = Utils.gen(imMessage);
            ChatSdkClient.getInstance().getChatSdkMessageListener().onAddMessage(chatSdkMessage);
        }
        if (ChatSdkClient.getInstance().getChatSdkConversationListener() != null) {
            ChatSdkConversation chatSdkConversation = Utils.gen(conversation);
            ChatSdkClient.getInstance().getChatSdkConversationListener().onUpdateConversation(chatSdkConversation);
        }
    }

    public static void receiveSticker(int msgId, int toId, int userId, int catId, String stickerName, long created) {
        // Save message to db
        Date date = new Date(created);
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);
        String message = Common.context.getString(R.string.chatsdk_emotion);

        IMMessage imMessage = new IMMessage(Common.userId, toId, message, strTime, Constant.TYPE_STICKER_SENT,
                Constant.CHAT_TYPE_GROUP);
        imMessage.setMsgId(msgId);
        imMessage.setState(Constant.MESSAGE_SENDING);
        imMessage.setIsRead(Constant.MESSAGE_READ);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setStickerCategory(catId);
        imMessage.setStickerName(stickerName);
        imMessage.setSenderId(Common.userId);
        imMessage.setCreated(created);
        String path = "";
        if (catId == 1) {
            // path = "assets://01/" + imMessage.getStickerName();
//			if (stickerName.charAt(0) == '0') {
//				stickerName = stickerName.substring(1, 2);
//			} else {
//				stickerName = stickerName.substring(0, 2);
//			}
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

        int conId = 0;
        Conversation conversation = Common.messageDb.getConversationByUserId(toId, Constant.CHAT_TYPE_GROUP);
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

        AzContact contact = UserManager.getInstance().getContactUserId(Common.userId);
        String strConversation = "";
        if (contact != null)
            strConversation = contact.getName() + ": " + imMessage.getText();

        conversation.setUserId(toId);
        conversation.setChatType(Constant.CHAT_TYPE_GROUP);
        conversation.setText(strConversation);
        conversation.setDatetime(imMessage.getDatetime());
        conversation.setType(Constant.TYPE_STICKER_SENT);
        conversation.setLastMsgId(msgId);
        conversation.setMsgType(Constant.CON_MSG_SEND);
        conversation.setShortDate(Utils.getConversationTime(imMessage.getDatetime(), Common.context));
        conversation.setTotalUnread(totalUnread);
        conversation.setLastMsgUnread(0);
        Group group = Common.userDb.getGroupByGroupId(toId);
        if (group != null && group.getGroupName() != null) {
            String name = group.getGroupName();
            conversation.setName(name);
            conversation.setAvatar(group.getAvatarSmall());
        }
        if (isExist) {
            Common.messageDb.updateConversation(conversation);
        } else {
            conId = Common.messageDb.insertConversation(conversation);
        }
        imMessage.setConversationId(conId);
        Common.messageDb.updateConversationId(imMessage);

        NotifyService.notifyHaveMessageFromMe(imMessage);
        // HaveMessage.sendReport(msgId, fromId);
//        Common.mSendPacketBusiness.responseMessageGroup(imMessage);
    }

    public void receiverLocation(int msgId, int toId, int userId, String latitude, String longitude, String address, long created) {
        Date date = new Date(created);
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);
        IMMessage imMessage = new IMMessage(Common.userId, toId, address, strTime, Constant.TYPE_LOCATION_SENT,
                Constant.CHAT_TYPE_GROUP);
        imMessage.setMsgId(msgId);
        imMessage.setLatitude(latitude);
        imMessage.setLongitude(longitude);
        imMessage.setAddress(address);
        imMessage.setPath("");
        imMessage.setIsRead(Constant.MESSAGE_READ);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setSenderId(Common.userId);
        int messageId = Common.messageDb.insertMessage(imMessage);
        imMessage.setId(messageId);
        imMessage.setCreated(created);
        imMessage.setSenderId(Common.userId);

        // Save conversation
        int conId = 0;
        Conversation conversation = Common.messageDb.getConversationByUserId(toId, Constant.CHAT_TYPE_GROUP);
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

        AzContact contact = UserManager.getInstance().getContactUserId(Common.userId);
        String strConversation = "";
        if (contact != null)
            strConversation = contact.getName() + ": " + imMessage.getText();
//        AzContact user = UserManager.getInstance().getContactUserId(userId);
//        if (user != null && user.getName() != null) {
//            strConversation = user.getName() + ": " + strConversation;
//        }
        conversation.setUserId(toId);
        conversation.setText(strConversation);
        conversation.setDatetime(strTime);
        conversation.setLastMsgId(msgId);
        conversation.setMsgType(Constant.CON_MSG_SEND);
        conversation.setType(Constant.TYPE_LOCATION_SENT);
        conversation.setChatType(Constant.CHAT_TYPE_GROUP);
        conversation.setTotalUnread(totalUnread);
        conversation.setLastMsgUnread(0);
        if (Common.context != null) {
            conversation.setShortDate(Utils.getConversationTime(strTime, Common.context));
        }
        Group group = Common.userDb.getGroupByGroupId(toId);
        if (group != null && group.getGroupName() != null) {
            String name = group.getGroupName();
            conversation.setName(name);
            conversation.setAvatar(group.getAvatarSmall());
        }
        if (isExist) {
            Common.messageDb.updateConversation(conversation);
        } else {
            conId = Common.messageDb.insertConversation(conversation);
        }

        imMessage.setConversationId(conId);
        Common.messageDb.updateConversationId(imMessage);

        // notify new messages
        NotifyService.notifyHaveMessageFromMe(imMessage);
        // Send message report
        // HaveMessage.sendReport(msgId, fromId);
//        Common.mSendPacketBusiness.responseMessageGroup(imMessage);
    }

    public static IMMessage saveFileMessageGroupFromMe(String filePath, int toId, int userId, String text, int type,
                                                       String strConversation, double duration, Date date, int msgId, int length,
                                                       int forwardId, String forwardName, String width, String height, String fileThumb) {
        Attachment attachment = new Attachment();
        attachment.setType(Constant.ATTACHMENT_TYPE_IMAGE);
        attachment.setPath(filePath);
//        if(fileThumb != null && fileThumb.length() >0) {
//            attachment.setThumbVideo(fileThumb);
//        }
        int attachmentId = Common.messageDb.saveAttachment(attachment);

        SimpleDateFormat sdf = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String datetime = sdf.format(date);
        IMMessage imMessage = new IMMessage(Common.userId, toId, text, datetime, type, Constant.CHAT_TYPE_GROUP);
        imMessage.setAttachment(attachmentId);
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
        imMessage.setSenderId(Common.userId);
        imMessage.setLatitude(width);
        imMessage.setLongitude(height);
//        if(fileThumb != null && fileThumb.length() >0) {
//            imMessage.setThumbnailUrl(fileThumb);
//            imMessage.setThumbnail(fileThumb);
//        }

        // Save message
        int messageId = Common.messageDb.insertMessage(imMessage);
        imMessage.setId(messageId);
        attachment.setMessageId(messageId);
        Common.messageDb.updateMessageId(attachment);

        // Save conversation
        int conId = 0;
        Conversation conversation = Common.messageDb.getConversationByUserId(toId, Constant.CHAT_TYPE_GROUP);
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
        AzContact user = UserManager.getInstance().getContactUserId(userId);
        if (user != null && user.getName() != null) {
            strConversation = user.getName() + ": " + strConversation;
        }
        conversation.setUserId(toId);
        conversation.setLastMsgId(imMessage.getMsgId());
        conversation.setText(strConversation);
        conversation.setDatetime(datetime);
        conversation.setMsgType(Constant.CON_MSG_SEND);
        conversation.setType(type);
        conversation.setChatType(Constant.CHAT_TYPE_GROUP);
        conversation.setTotalUnread(totalUnread);
        conversation.setLastMsgUnread(0);
        if (Common.context != null) {
            conversation.setShortDate(Utils.getConversationTime(datetime, Common.context));
        }
        Group group = Common.userDb.getGroupByGroupId(toId);
        if (group != null && group.getGroupName() != null) {
            String name = group.getGroupName();
            conversation.setName(name);
            conversation.setAvatar(group.getAvatarSmall());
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
        return imMessage;
    }
}
