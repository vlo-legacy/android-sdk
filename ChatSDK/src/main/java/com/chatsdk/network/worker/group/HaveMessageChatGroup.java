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
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

import org.json.JSONException;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author Zaider
 */
public class HaveMessageChatGroup extends ProcessorBase {
    @Override
    public void process(Packet packet) {
        // Các thành viên trong nhóm sẽ nhận được:
        // HAVE_MESSAGE_CHAT_GROUP | DATA={"time":1451987011,"created":1451987011115,"msgId":57399989,"from":23,"group":21,"type":0,"msg":"Cùig"}

        if (packet.getLength() <= 8) {
            return;
        }
        packet.decodeJson();
        int groupId = 0;
        int msgId = 0;
        int senderId = 0;
        int type = 0;
        String msg = null;
        String url = null;
        double duration = 0;
        long created = 0;
        String width = "", height = "";
        try {
            width = packet.optFieldString("width", "");
            height = packet.optFieldString("height", "");
            senderId = packet.getFieldInt(Constant.ChatGroup.Data.GROUP_FROM);
            msgId = packet.getFieldInt(Constant.ChatGroup.Data.GROUP_MSG_ID);
            groupId = packet.getFieldInt(Constant.ChatGroup.Data.GROUP_ID);
            created = (long) packet.getField("created");
            type = packet.getFieldInt("type");
            if (created == 0)
                created = new Date().getTime();

            //send online
            NotifyService.notifyPresence(senderId, Constant.STATUS_ONLINE, 0);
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
        AzContact fromUser = UserManager.getInstance().getContactUserId(senderId);
        if (fromUser == null) {
            groupCheck.putUserId(senderId);
            WaitForUserInfoPacket.put(senderId, packet);
            return;
        } else {
            groupCheck.removeUserId(senderId);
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
            switch (type) {
                case Constant.TYPE_GROUP_MESSAGE: {
                    msg = packet.getFieldString(Constant.ChatGroup.Data.GROUP_MSG);
                    receiverMessage(msg, msgId, groupId, senderId, Constant.TYPE_MESSAGE_INCOME, created);
                }
                break;
                case Constant.TYPE_GROUP_IMAGE: {
                    url = packet.getFieldString("url");
                    String text = Common.context.getString(R.string.chatsdk_photo_message);
                    IMMessage imMessage = saveFileMessageGroup(url, groupId, senderId, text,
                            Constant.TYPE_PICTURE_URL, text, duration, new Date(created), msgId, 0, forwardId, forwardName, width, height, null);
                    // Utils.sendFileReport(msgId, senderId);
                    Common.mSendPacketBusiness.responseMessageGroup(imMessage);
                }
                break;
                case Constant.TYPE_GROUP_VOICE: {
                    url = packet.getFieldString("url");
                    duration = packet.optFieldDouble("duration", 0d);
                    String text = Utils.getCallTime((long) duration * 1000);
                    String strMsg = Common.context.getString(R.string.chatsdk_voice_msg);
                    IMMessage imMessage = saveFileMessageGroup(url, groupId, senderId, text,
                            Constant.TYPE_AUDIO_URL, strMsg, duration, new Date(created), msgId, 0, forwardId, forwardName, width, height, null);
                    // Utils.sendFileReport(msgId, senderId);
                    Common.mSendPacketBusiness.responseMessageGroup(imMessage);
                }
                break;
                case Constant.TYPE_GROUP_STICKER: {
                    String name = packet.getFieldString("imgName");
                    int catId = packet.getFieldInt("catId");
                    receiveSticker(msgId, groupId, senderId, catId, name, created);
                }
                break;
                case Constant.TYPE_GROUP_LOCATION: {
                    String address = packet.optFieldString("addr", Common.context.getString(R.string.chatsdk_location));
                    String latitude = packet.optFieldString("lat", "0");
                    String longitude = packet.optFieldString("long", "0");
                    receiverLocation(msgId, groupId, senderId, latitude, longitude, address, created);
                }
                break;

//                {
//                    url = packet.getFieldString("url");
//                    int fileLenght = packet.getFieldInt("fileLength");
//                    String textMessage = packet.getFieldString("fileName");
//                    String textConversation = packet.getFieldString("fileName");
//                    String thumbVideo = packet.getFieldString("thumbnailUrl");
//                    Log.e("haveMsgGroup", thumbVideo+"");
//
//                    IMMessage imMessage = saveFileMessageGroup(url, getGroupIdOfSupport, senderId, textMessage,
//                            Constant.TYPE_VIDEO_INCOME, textConversation, duration, new Date(created), msgId, fileLenght,
//                            forwardId, forwardName, width, height, thumbVideo);
//                    Common.mSendPacketBusiness.responseMessageGroup(imMessage);
//                }
//                break;
                case Constant.TYPE_GROUP_VIDEO:
                case Constant.TYPE_GROUP_FILE: {
                    url = packet.getFieldString("url");

                    int fileLenght = packet.optFieldInt("fileLength", 0);
                    String textMessage = packet.optFieldString("fileName", Common.context.getString(R.string.chatsdk_file_message));
                    String textConversation = packet.optFieldString("fileName", Common.context.getString(R.string.chatsdk_file_message));
                    IMMessage imMessage = saveFileMessageGroup(url, groupId, senderId, textMessage,
                            Constant.TYPE_FILE_INCOME, textConversation, duration, new Date(created), msgId, fileLenght,
                            forwardId, forwardName, width, height, null);
                    // Utils.sendFileReport(msgId, senderId);
                    Common.mSendPacketBusiness.responseMessageGroup(imMessage);
                }
                break;
                default:
                    break;
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    // trong chat group: fromId = getGroupIdOfSupport, userId = user send msg
    public static void receiverMessage(String message, int msgId, int fromId, int senderId, int messageType, long created) {
        // Save message to db
        Date date = new Date(created);
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);
        IMMessage imMessage = new IMMessage(fromId, Common.userId, message, strTime, messageType,
                Constant.CHAT_TYPE_GROUP);
        imMessage.setMsgId(msgId);
        imMessage.setIsRead(Constant.MESSAGE_UNREAD);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setSenderId(senderId);
        imMessage.setCreated(created);

        int messageId = Common.messageDb.insertMessage(imMessage);
        imMessage.setId(messageId);
        // Save conversation
        Conversation conversation = Common.messageDb.getConversationByUserId(fromId, Constant.CHAT_TYPE_GROUP);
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
        if (isUpdate) {
            conversation.setUserId(fromId);
            AzContact user = UserManager.getInstance().getContactUserId(senderId);
            if (user != null && user.getName() != null) {
                message = user.getName() + ": " + message;
            }
            conversation.setText(message);
            conversation.setDatetime(strTime);
            conversation.setLastMsgId(msgId);
            conversation.setMsgType(Constant.CON_MSG_RECEIVE);
            conversation.setType(messageType);
            conversation.setChatType(Constant.CHAT_TYPE_GROUP);
            conversation.setTotalUnread(totalUnread + 1);
            if (conversation.getLastMsgUnread() == 0 && (conversation.getChatType() != Common.chatType || conversation.getUserId() != Common.chatId)) {
                conversation.setLastMsgUnread(imMessage.getCreated());
            }
            Group group = Common.userDb.getGroupByGroupId(fromId);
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
        NotifyService.notifyHaveMessage(imMessage);
        if (ChatSdkClient.getInstance().getChatSdkMessageListener() != null) {
            ChatSdkMessage chatSdkMessage = Utils.gen(imMessage);
            ChatSdkClient.getInstance().getChatSdkMessageListener().onAddMessage(chatSdkMessage);
        }
        if (ChatSdkClient.getInstance().getChatSdkConversationListener() != null) {
            ChatSdkConversation chatSdkConversation = Utils.gen(conversation);
            ChatSdkClient.getInstance().getChatSdkConversationListener().onUpdateConversation(chatSdkConversation);
        }

        Common.mSendPacketBusiness.responseMessageGroup(imMessage);

        if (ChatSdkClient.getInstance().getCountNotifyListener() != null) {
            //get list message
            ChatSdkClient.getInstance().getCountNotifyListener().onUpdateCountNotify(Common.messageDb.getCountMessageUnread());
        }
    }

    public static void receiveSticker(int msgId, int fromId, int userId, int catId, String stickerName, long created) {
        // Save message to db
        Date date = new Date(created);
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);
        String message = Common.context.getString(R.string.chatsdk_emotion);

        IMMessage imMessage = new IMMessage(fromId, Common.userId, message, strTime, Constant.TYPE_STICKER_INCOME,
                Constant.CHAT_TYPE_GROUP);
        imMessage.setMsgId(msgId);
        imMessage.setState(Constant.MESSAGE_DELIVERED);
        imMessage.setIsRead(Constant.MESSAGE_UNREAD);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setStickerCategory(catId);
        imMessage.setStickerName(stickerName);
        imMessage.setSenderId(userId);
        imMessage.setCreated(created);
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

        int conId = 0;
        Conversation conversation = Common.messageDb.getConversationByUserId(fromId, Constant.CHAT_TYPE_GROUP);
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

        String strConversation = message;
        AzContact user = UserManager.getInstance().getContactUserId(userId);
        if (user != null && user.getName() != null) {
            strConversation = user.getName() + ": " + strConversation;
        }
        conversation.setUserId(fromId);
        conversation.setChatType(Constant.CHAT_TYPE_GROUP);
        conversation.setText(strConversation);
        conversation.setDatetime(imMessage.getDatetime());
        conversation.setType(Constant.TYPE_STICKER_INCOME);
        conversation.setLastMsgId(msgId);
        conversation.setMsgType(Constant.CON_MSG_RECEIVE);
        conversation.setShortDate(Utils.getConversationTime(imMessage.getDatetime(), Common.context));
        conversation.setState(Constant.MESSAGE_DELIVERED);
        conversation.setTotalUnread(totalUnread + 1);
        if (conversation.getLastMsgUnread() == 0 && (conversation.getChatType() != Common.chatType || conversation.getUserId() != Common.chatId)) {
            conversation.setLastMsgUnread(imMessage.getCreated());
        }
        Group group = Common.userDb.getGroupByGroupId(fromId);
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

        NotifyService.notifyHaveMessage(imMessage);
        // HaveMessage.sendReport(msgId, fromId);
        Common.mSendPacketBusiness.responseMessageGroup(imMessage);

        if (ChatSdkClient.getInstance().getCountNotifyListener() != null) {
            //get list message
            ChatSdkClient.getInstance().getCountNotifyListener().onUpdateCountNotify(Common.messageDb.getCountMessageUnread());
        }

        if (ChatSdkClient.getInstance().getChatSdkConversationListener() != null) {
            ChatSdkConversation chatSdkConversation = Utils.gen(conversation);
            ChatSdkClient.getInstance().getChatSdkConversationListener().onUpdateConversation(chatSdkConversation);
        }

        if (ChatSdkClient.getInstance().getChatSdkMessageListener() != null) {
            ChatSdkMessage chatSdkMessage = Utils.gen(imMessage);
            ChatSdkClient.getInstance().getChatSdkMessageListener().onAddMessage(chatSdkMessage);
        }
    }

    public void receiverLocation(int msgId, int fromId, int userId, String latitude, String longitude, String address, long created) {
        Date date = new Date(created);
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);
        IMMessage imMessage = new IMMessage(fromId, Common.userId, address, strTime, Constant.TYPE_LOCATION_INCOME,
                Constant.CHAT_TYPE_GROUP);
        imMessage.setMsgId(msgId);
        imMessage.setLatitude(latitude);
        imMessage.setLongitude(longitude);
        imMessage.setAddress(address);
        imMessage.setPath("");
        imMessage.setIsRead(Constant.MESSAGE_UNREAD);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setSenderId(userId);
        imMessage.setCreated(created);
        int messageId = Common.messageDb.insertMessage(imMessage);
        imMessage.setId(messageId);

        // Save conversation
        int conId = 0;
        Conversation conversation = Common.messageDb.getConversationByUserId(fromId, Constant.CHAT_TYPE_GROUP);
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

        String strConversation = imMessage.getText();
        AzContact user = UserManager.getInstance().getContactUserId(userId);
        if (user != null && user.getName() != null) {
            strConversation = user.getName() + ": " + strConversation;
        }
        conversation.setUserId(fromId);
        conversation.setText(strConversation);
        conversation.setDatetime(strTime);
        conversation.setLastMsgId(msgId);
        conversation.setMsgType(Constant.CON_MSG_RECEIVE);
        conversation.setType(Constant.TYPE_LOCATION_INCOME);
        conversation.setChatType(Constant.CHAT_TYPE_GROUP);
        conversation.setTotalUnread(totalUnread + 1);
        if (conversation.getLastMsgUnread() == 0 && (conversation.getChatType() != Common.chatType || conversation.getUserId() != Common.chatId)) {
            conversation.setLastMsgUnread(imMessage.getCreated());
        }
        if (Common.context != null) {
            conversation.setShortDate(Utils.getConversationTime(strTime, Common.context));
        }
        Group group = Common.userDb.getGroupByGroupId(fromId);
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
        NotifyService.notifyHaveMessage(imMessage);
        // Send message report
        // HaveMessage.sendReport(msgId, fromId);
        Common.mSendPacketBusiness.responseMessageGroup(imMessage);

        if (ChatSdkClient.getInstance().getCountNotifyListener() != null) {
            //get list message
            ChatSdkClient.getInstance().getCountNotifyListener().onUpdateCountNotify(Common.messageDb.getCountMessageUnread());
        }
        if (ChatSdkClient.getInstance().getChatSdkConversationListener() != null) {
            ChatSdkConversation chatSdkConversation = Utils.gen(conversation);
            ChatSdkClient.getInstance().getChatSdkConversationListener().onUpdateConversation(chatSdkConversation);
        }

    }

    public static IMMessage saveFileMessageGroup(String filePath, int fromId, int senderId, String text, int type,
                                                 String strConversation, double duration, Date date, int msgId, int length,
                                                 int forwardId, String forwardName, String width, String height, String fileThumb) {
        Attachment attachment = new Attachment();
        attachment.setType(Constant.ATTACHMENT_TYPE_IMAGE);
        attachment.setPath(filePath);
        if (fileThumb != null && fileThumb.length() > 0) {
            attachment.setThumbVideo(fileThumb);
        }
        int attachmentId = Common.messageDb.saveAttachment(attachment);

        SimpleDateFormat sdf = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String datetime = sdf.format(date);
        IMMessage imMessage = new IMMessage(fromId, Common.userId, text, datetime, type, Constant.CHAT_TYPE_GROUP);
        imMessage.setAttachment(attachmentId);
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
        imMessage.setLatitude(width);
        imMessage.setLongitude(height);
        if (fileThumb != null && fileThumb.length() > 0) {
            imMessage.setThumbnailUrl(fileThumb);
//            imMessage.setThumbnail(fileThumb);
        }

        // Save message
        int messageId = Common.messageDb.insertMessage(imMessage);
        imMessage.setId(messageId);
        attachment.setMessageId(messageId);
        Common.messageDb.updateMessageId(attachment);

        // Save conversation
        int conId = 0;
        Conversation conversation = Common.messageDb.getConversationByUserId(fromId, Constant.CHAT_TYPE_GROUP);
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
        AzContact user = UserManager.getInstance().getContactUserId(senderId);
        if (user != null && user.getName() != null) {
            strConversation = user.getName() + ": " + strConversation;
        }
        conversation.setUserId(fromId);
        conversation.setLastMsgId(imMessage.getMsgId());
        conversation.setText(strConversation);
        conversation.setDatetime(datetime);
        conversation.setMsgType(Constant.CON_MSG_RECEIVE);
        conversation.setType(type);
        conversation.setChatType(Constant.CHAT_TYPE_GROUP);
        conversation.setTotalUnread(totalUnread + 1);
        if (conversation.getLastMsgUnread() == 0 && (conversation.getChatType() != Common.chatType || conversation.getUserId() != Common.chatId)) {
            conversation.setLastMsgUnread(imMessage.getCreated());
        }
        if (Common.context != null) {
            conversation.setShortDate(Utils.getConversationTime(datetime, Common.context));
        }
        Group group = Common.userDb.getGroupByGroupId(fromId);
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
        NotifyService.notifyHaveMessage(imMessage);
        //ban broad cast update list file
        NotifyService.notifyAddNewFile(imMessage);

        if (ChatSdkClient.getInstance().getCountNotifyListener() != null) {
            //get list message
            ChatSdkClient.getInstance().getCountNotifyListener().onUpdateCountNotify(Common.messageDb.getCountMessageUnread());
        }
        if (ChatSdkClient.getInstance().getChatSdkConversationListener() != null) {
            ChatSdkConversation chatSdkConversation = Utils.gen(conversation);
            ChatSdkClient.getInstance().getChatSdkConversationListener().onUpdateConversation(chatSdkConversation);
        }


        return imMessage;
    }
}
