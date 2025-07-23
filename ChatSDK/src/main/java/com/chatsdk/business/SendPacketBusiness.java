package com.chatsdk.business;

import android.graphics.BitmapFactory;
import android.util.Log;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.R;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.GroupUtils;
import com.chatsdk.common.PrefUtils;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.network.connect.ConnectionManager;
import com.chatsdk.network.connect.PacketSenderThread;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;
import com.chatsdk.network.worker.ListConversation;
import com.chatsdk.network.worker.ListMessage;
import com.chatsdk.service.NotifyService;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

public class SendPacketBusiness {
    public static void sendMakeChatGroup(String groupName, List<Integer> userIds) {
        if (groupName == null || userIds.size() <= 0)
            return;
        Packet packet = new Packet(ServiceType.MAKE_CHAT_GROUP);
        JSONArray jsonMembers = new JSONArray(userIds);
        packet.setField(Constant.ChatGroup.Data.GROUP_MEMBER, jsonMembers);
        packet.setField(Constant.ChatGroup.Data.GROUP_NAME, groupName);
        packet.setField("msgId", ++Common.messageId);
        packet.setField("tag", GroupUtils.tag);
        PacketSenderThread.getInstance().send(packet);
    }

    public static void sendMakePublicChat(String groupName, List<Integer> userIds) {
        Packet packet = new Packet(ServiceType.MAKE_CHAT_GROUP);
        JSONArray jsonMembers = new JSONArray(userIds);
        packet.setField(Constant.ChatGroup.Data.GROUP_MEMBER, jsonMembers);
        packet.setField(Constant.ChatGroup.Data.GROUP_NAME, groupName);
        packet.setField("type", 1);
        packet.setField("msgId", ++Common.messageId);
        PacketSenderThread.getInstance().send(packet);
    }

    public void sendMessageToGroup(IMMessage imMessage, String groupname) {
        Packet packet = new Packet(ServiceType.MESSAGE_CHAT_GROUP);
        packet.setField(Constant.ChatGroup.Data.GROUP_MSG, imMessage.getText());
        packet.setField(Constant.ChatGroup.Data.GROUP_MSG_ID, imMessage.getMsgId());
        packet.setField(Constant.ChatGroup.Data.GROUP_ID, imMessage.getToUserId());
        packet.setField(Constant.ChatGroup.Data.GROUP_ID, imMessage.getToUserId());
        packet.setField("groupName", groupname);
        sendPacketMessage(imMessage, packet);
    }

    public void sendFileToGroup(IMMessage imMessage, String name, int length, String strUrl, int type, String groupname) {
        Packet packet = new Packet(ServiceType.MESSAGE_CHAT_GROUP);
        packet.setField("group", imMessage.getToUserId());
        packet.setField("msgId", imMessage.getMsgId());
        packet.setField("type", type);
        packet.setField("duration", imMessage.getDuration());
        packet.setField("url", strUrl);
        packet.setField("fileName", name);
        packet.setField("fileLength", length);
        packet.setField("msgSenderId", imMessage.getForwardFromId());
        packet.setField("groupName", groupname);
        packet.setField("thumbnailUrl", imMessage.getThumbnailUrl());
        //check image thi gui them width va height
        if (type == 1) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(imMessage.getPath(), options);
            packet.setField("width", options.outWidth);
            packet.setField("height", options.outHeight);
        }
        packet.setMsgId(imMessage.getMsgId());
        sendPacketMessage(imMessage, packet);
    }

    public void sendStickerToGroup(IMMessage imMessage, int cateId, String name, String groupname, int width, int height) {
        Packet packet = new Packet(ServiceType.MESSAGE_CHAT_GROUP);
        packet.setField(Constant.ChatGroup.Data.GROUP_ID, imMessage.getToUserId());
        packet.setField(Constant.ChatGroup.Data.GROUP_MSG_ID, imMessage.getMsgId());
        packet.setField(Constant.ChatGroup.Data.GROUP_TYPE, Constant.TYPE_GROUP_STICKER);
        packet.setField(Constant.ChatGroup.Data.GROUP_CATID, cateId);
        packet.setField(Constant.ChatGroup.Data.GROUP_IMGNAME, name);
        packet.setField(Constant.ChatGroup.Data.GROUP_URL, Constant.URL_STICKER + cateId + "/" + name);
        packet.setField(Constant.ChatGroup.Data.GROUP_MSG_ID, imMessage.getMsgId());
        packet.setMsgId(imMessage.getMsgId());
        packet.setField("groupName", groupname);
        packet.setField("width", width);
        packet.setField("height", height);
        sendPacketMessage(imMessage, packet);
    }

    public void sendLocationToGroup(IMMessage imMessage, String groupname) {
        Packet packet = new Packet(ServiceType.MESSAGE_CHAT_GROUP);
        packet.setField(Constant.ChatGroup.Data.GROUP_MSG_ID, imMessage.getMsgId());
        packet.setField(Constant.ChatGroup.Data.GROUP_ID, imMessage.getToUserId());
        packet.setField(Constant.ChatGroup.Data.GROUP_LAT, Double.parseDouble(imMessage.getLatitude()));
        packet.setField(Constant.ChatGroup.Data.GROUP_LONG, Double.parseDouble(imMessage.getLongitude()));
        packet.setField(Constant.ChatGroup.Data.GROUP_ADDR, imMessage.getAddress());
        packet.setField(Constant.ChatGroup.Data.GROUP_TYPE, Constant.TYPE_GROUP_LOCATION);
        packet.setMsgId(imMessage.getMsgId());
        packet.setField("groupName", groupname);
        sendPacketMessage(imMessage, packet);
    }

    public void responseMessageGroup(IMMessage imMessage) {
        Packet packet = new Packet(ServiceType.MESSAGE_CHAT_GROUP_REPORT);
        packet.setField(Constant.ChatGroup.Data.GROUP_MSG_ID, imMessage.getMsgId());
        packet.setField(Constant.ChatGroup.Data.GROUP_ID, imMessage.getFromUserId());
        packet.setField(Constant.ChatGroup.Data.GROUP_SENDER, imMessage.getSenderId());
        PacketSenderThread.getInstance().send(packet);
        System.out.print("sendReportMessageGroup: " + packet.toString());
    }

    public static void responseMessageGroup(int msgId, int groupId, int msgSender) {
        Packet packet = new Packet(ServiceType.MESSAGE_CHAT_GROUP_REPORT);
        packet.setField("msgId", msgId);
        packet.setField("group", groupId);
        packet.setField("msgSender", msgSender);
        PacketSenderThread.getInstance().send(packet);
        System.out.print("sendReportMessageGroup: " + packet.toString());
    }

    public static void sendInviteChatGroup(int groupId, List<Integer> userIds) {
        // INVITE_CHAT_GROUP | DATA={"members":[1,30],"group":8}
        Packet packet = new Packet(ServiceType.INVITE_CHAT_GROUP);
        JSONArray jsonMembers = new JSONArray(userIds);
        packet.setField(Constant.ChatGroup.Data.GROUP_MEMBER, jsonMembers);
        packet.setField(Constant.ChatGroup.Data.GROUP_ID, groupId);
        packet.setField("msgId", ++Common.messageId);
        PacketSenderThread.getInstance().send(packet);
        System.out.print("sendInviteChatGroup: " + packet.toString());
    }

    public static void getGroupInfoFromServer(int groupId) {
        Packet userInfoPacket = new Packet(ServiceType.CHAT_GROUP_INFO);
        userInfoPacket.setField(Constant.ChatGroup.Data.GROUP_ID, groupId);
        PacketSenderThread.getInstance().send(userInfoPacket);
    }

    public static void joinPublicGroup(int groupId) {
        Packet packet = new Packet(ServiceType.CHAT_GROUP_JOIN_PUBLIC);
        packet.setField("group", groupId);
        packet.setField("msgId", ++Common.messageId);
        PacketSenderThread.getInstance().send(packet);
    }

    public void getListGroup() {
        Packet packet = new Packet(ServiceType.GET_LIST_CHAT_GROUP);
        PacketSenderThread.getInstance().send(packet);
        System.out.print("getListGroup: " + packet.toString() + "\n");
    }

    public static void getListGroupPublic() {
        Packet packet = new Packet(ServiceType.CHAT_GROUP_GET_LIST_PUBLIC);
        PacketSenderThread.getInstance().send(packet);
        System.out.print("getListGroupPublic: " + packet.toString() + "\n");
    }

    /**
     * Gui yeu cau moi thanh vien ra khoi nhom
     *
     * @param groupId eg: LEAVE_CHAT_GROUP | DATA={"leaveUser":1020,"group":8}
     */
    public void sendRequestDeleteMemberFromGroup(int groupId, int leaveUserId) {
        Packet packet = new Packet(ServiceType.LEAVE_CHAT_GROUP);
        packet.setField(Constant.ChatGroup.Data.GROUP_ID, groupId);
        packet.setField(Constant.ChatGroup.Data.GROUP_LEAVE_USER, leaveUserId);
        packet.setField("msgId", ++Common.messageId);
        PacketSenderThread.getInstance().send(packet);
        System.out.print("sendRequestLeaveGroupForMember: " + packet.toString() + "\n");
    }

    /**
     * Gui yeu cau roi nhom cua member
     *
     * @param groupId eg: LEAVE_CHAT_GROUP | DATA={"leaveUser":1020,"group":8}
     */
    public void sendRequestLeaveGroupForMember(int groupId) {
        Packet packet = new Packet(ServiceType.LEAVE_CHAT_GROUP);
        packet.setField(Constant.ChatGroup.Data.GROUP_ID, groupId);
        packet.setField(Constant.ChatGroup.Data.GROUP_LEAVE_USER, Common.userId);
        packet.setField("msgId", ++Common.messageId);
        PacketSenderThread.getInstance().send(packet);
        System.out.print("sendRequestLeaveGroupForMember: " + packet.toString() + "\n");
    }

    /**
     * Gui yeu cau roi nhom cua admin
     *
     * @param groupId eg: LEAVE_CHAT_GROUP |
     *                DATA={"newAdmin":1,"leaveUser":1020,"group":8}
     */
    public void sendRequestLeaveGroupForAdmin(int groupId, int newAdminId) {
        Packet packet = new Packet(ServiceType.LEAVE_CHAT_GROUP);
        packet.setField(Constant.ChatGroup.Data.GROUP_ID, groupId);
        packet.setField(Constant.ChatGroup.Data.GROUP_LEAVE_USER, Common.userId);
        packet.setField(Constant.ChatGroup.Data.GROUP_NEW_ADMIN, newAdminId);
        packet.setField("msgId", ++Common.messageId);
        PacketSenderThread.getInstance().send(packet);
        System.out.print("sendRequestLeaveGroupForAdmin: " + packet.toString() + "\n");
    }

    /**
     * CHAT_GROUP_RENAME | DATA={"name":"thu ten moi","group":6}
     */
    public static void sendRequestRenameGroup(int groupId, String newName) {
        Packet packet = new Packet(ServiceType.CHAT_GROUP_RENAME);
        packet.setField(Constant.ChatGroup.Data.GROUP_ID, groupId);
        packet.setField(Constant.ChatGroup.Data.GROUP_NAME, newName);
        packet.setField("msgId", ++Common.messageId);
        PacketSenderThread.getInstance().send(packet);
        System.out.print("sendRequestRenameGroup: " + packet.toString() + "\n");
    }

    /**
     * CHAT_GROUP_TYPING | DATA={"group":6}
     */
    public static void sendChatGroupTyping(int groupId) {
        Packet packet = new Packet(ServiceType.CHAT_GROUP_TYPING);
        packet.setField("group", groupId);
        PacketSenderThread.getInstance().send(packet);
        System.out.print("sendChatGroupTyping: " + packet.toString() + "\n");
    }

    /**
     * Message Solo
     *
     * @param imMessage
     */
    // public void sendImageToUser(IMMessage imMessage, String strUrl, String
    // fileName, int length) {
    // Packet packet = new Packet(ServiceType.MESSAGE_FILE_URL);
    // packet.setField("to", imMessage.getToUserId());
    // packet.setField("msgId", imMessage.getLastMsgId());
    // packet.setField("type", Constant.TYPE_GROUP_IMAGE);
    // packet.setField("url", strUrl);
    // packet.setField("fileName", fileName);
    // packet.setField("fileLength", length);
    // packet.setLastMsgId(imMessage.getLastMsgId());
    // sendPacketMessage(imMessage, packet);
    // }
    public void sendMessageToUser(IMMessage imMessage) {
        Packet packet = Utils.createMsgPacket(Common.messageId, imMessage.getToUserId(), imMessage.getText());
        sendPacketMessage(imMessage, packet);
    }

    public void sendStickerToUser(IMMessage imMessage, int catId, String name, int width, int height) {
        Packet packet = new Packet(ServiceType.MESSAGE_STICKER);
        packet.setField("to", imMessage.getToUserId());
        packet.setField("id", imMessage.getMsgId());
        packet.setField("catId", catId);
        packet.setField("imgName", name);
        packet.setField("width", width);
        packet.setField("height", height);
        packet.setField("url", Constant.URL_STICKER + catId + "/" + name);
        packet.setMsgId(imMessage.getMsgId());
        packet.setUserId(imMessage.getToUserId());
        sendPacketMessage(imMessage, packet);
    }

    public void sendLocationToUser(IMMessage imMessage) {
        Packet packet = new Packet(ServiceType.SEND_LOCATION);
        packet.setField("id", imMessage.getMsgId());
        packet.setField("to", imMessage.getToUserId());
        packet.setField("lat", Double.parseDouble(imMessage.getLatitude()));
        packet.setField("long", Double.parseDouble(imMessage.getLongitude()));
        packet.setField("addr", imMessage.getAddress());
        packet.setMsgId(imMessage.getMsgId());
        packet.setUserId(imMessage.getToUserId());
        sendPacketMessage(imMessage, packet);
    }

    public void sendFileToUser(IMMessage imMessage, String name, int length, String strUrl, int type) {
        Packet packet = new Packet(ServiceType.MESSAGE_FILE_URL);
        packet.setField("to", imMessage.getToUserId());
        packet.setField("id", imMessage.getMsgId());
        packet.setField("type", type);
        packet.setField("url", strUrl);
        packet.setField("fileLength", length);
        packet.setField("duration", imMessage.getDuration());
        packet.setField("fileName", name);
        packet.setField("msgSenderId", imMessage.getForwardFromId());
        if (type == 9) {
            packet.setField("thumbnailUrl", imMessage.getThumbnailUrl());
        }
        //check image thi gui them width va height
        if (type == 1) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(imMessage.getPath(), options);
            packet.setField("width", options.outWidth);
            packet.setField("height", options.outHeight);
        }
        packet.setMsgId(imMessage.getMsgId());
        sendPacketMessage(imMessage, packet);
    }

    public static void sendPacketMessage(IMMessage imMessage, Packet packet) {
        Log.i("TAG", "sendPacketMessage to Server: packet=" + packet);
        // check connect to server
        if (ConnectionManager.loggedInSlaveServer) {
            PacketSenderThread.getInstance().send(packet);
        } else {
            Log.i("TAG", "sendPacketMessage: Khong co ket noi den server roi");
            // set message error
            messageError(imMessage);
        }
    }

    public static void messageError(IMMessage imMessage) {
        if (imMessage != null) {
            imMessage.setState(Constant.MESSAGE_SEND_ERROR);
            Common.messageDb.updateMessageState(imMessage);

            // Update conversation delivered
            Conversation conversation = Common.messageDb.getConversationByUserId(imMessage.getToUserId(),
                    imMessage.getChatType());
            if (conversation != null) {
                String msgTime = imMessage.getDatetime();
                String conTime = conversation.getDatetime();
                if (msgTime.compareTo(conTime) >= 0) {
                    conversation.setState(Constant.MESSAGE_SEND_ERROR);
                    Common.messageDb.updateConversationState(conversation);
                }
            }
            NotifyService.notifyMessageSent(-4, imMessage.getMsgId(), imMessage.getToUserId(),
                    Constant.MESSAGE_SEND_ERROR);
        }
    }

    public static void sendAndCheckNetworkConnection(Packet packet) {
        if (Utils.checkNetwork(Common.context)) {
            PacketSenderThread.getInstance().send(packet);
        } else {
            Utils.reportMessage(Common.context, Common.context.getString(R.string.chatsdk_no_connection));
        }
    }

    public static void messageSendError(int msgId, int toUserId) {
        // Thong bao loi
        IMMessage imMessage = Common.messageDb.getSendMessageByMsgId(msgId, Common.userId);
        if (imMessage != null) {
            imMessage.setState(Constant.MESSAGE_SEND_ERROR);
            Common.messageDb.updateMessageState(imMessage);

            // Update conversation delivered
            Conversation conversation = Common.messageDb.getConversationByUserId(toUserId, imMessage.getChatType());
            if (conversation != null) {
                String msgTime = imMessage.getDatetime();
                String conTime = conversation.getDatetime();
                if (msgTime.compareTo(conTime) >= 0) {
                    conversation.setState(Constant.MESSAGE_SEND_ERROR);
                    Common.messageDb.updateConversationState(conversation);
                }
            }
            NotifyService.notifyMessageSent(-4, msgId, toUserId, Constant.MESSAGE_SEND_ERROR);
        }
    }

    public static void sendPacketOffline() {
        List<Packet> packets = Common.messageDb.getListPacket();
        for (Packet packet1 : packets) {
            PacketSenderThread.getInstance().send(packet1);
        }
    }

    public static void getListConversationByIds(int page, int lastCreated, int requestId, String chatIds) {
        Packet packet = new Packet(ServiceType.LIST_MODIFIED_SUPPORT_CONVERSATIONS);
        packet.setField("lastUpdate", PrefUtils.getLong(Constant.PREF_LAST_UPDATE_CONVERSATION, 0));
        packet.setField("page", page);
        packet.setField("lastCreated", lastCreated);
        packet.setField("requestId", requestId);
        packet.setField("chatIds", chatIds);
        PacketSenderThread.getInstance().send(packet);

    }

    public static void getListConversation() {
        Packet packet = new Packet(ServiceType.LIST_MODIFIED_CONVERSATIONS);
        packet.setField("lastUpdate", PrefUtils.getLong(Constant.PREF_LAST_UPDATE_CONVERSATION, 0));
        PacketSenderThread.getInstance().send(packet);
    }

    public static void getListConversation(int page) {
        Packet packet = new Packet(ServiceType.LIST_MODIFIED_CONVERSATIONS);
        packet.setField("lastCreated", 0);
        packet.setField("page", page);
        PacketSenderThread.getInstance().send(packet);

    }

    public static void getListFile() {
        Packet packet = new Packet(ServiceType.LIST_MODIFIED_FILES);
        packet.setField("lastUpdate", PrefUtils.getLong(Constant.PREF_LAST_UPDATE_FILE, 0));
        PacketSenderThread.getInstance().send(packet);
    }

    //{"lastMsgCreated":1449285801565,"chatId":70599,"lastUpdate":0,"type":1}
    public static void getListMessage(int chatId, int chatType, long lastUpdate) {
        if (!ListMessage.mapLastMsgUnread.containsKey(Integer.valueOf(chatId)))
            ListMessage.mapLastMsgUnread.remove(Integer.valueOf(chatId));
        Packet packet = new Packet(ServiceType.LIST_MODIFIED_MESSAGES);
        packet.setField("lastUpdate", lastUpdate);
        packet.setField("type", ListConversation.getChatTypeConvert(chatType));
        packet.setField("chatId", chatId);
        PacketSenderThread.getInstance().send(packet);
    }

    public static void getListMessagePage(int page, int chatId, int chatType, long lastCreated) {
        if (!ListMessage.mapLastMsgUnread.containsKey(Integer.valueOf(chatId)))
            ListMessage.mapLastMsgUnread.remove(Integer.valueOf(chatId));
        Packet packet = new Packet(ServiceType.LIST_MODIFIED_MESSAGES);
        packet.setField("page", page);
        packet.setField("lastCreated", lastCreated);
        packet.setField("type", ListConversation.getChatTypeConvert(chatType));
        packet.setField("chatId", chatId);
        PacketSenderThread.getInstance().send(packet);
    }


    //LIST_UNREAD_MESSAGES(173)
    //Request: {"chatId":70600,"type":1}
    public static void getListMessageUnread(int chatId, int chatType) {
        Packet packet = new Packet(ServiceType.LIST_UNREAD_MESSAGES);
        packet.setField("type", ListConversation.getChatTypeConvert(chatType));
        packet.setField("chatId", chatId);
        PacketSenderThread.getInstance().send(packet);
    }//{"lastMsgCreated":1449285801565,"chatId":70599,"lastUpdate":0,"type":1}

    public static void getListMessageBroadcast(int broadcastId, int chatType, long lastUpdate) {
        Packet packet = new Packet(ServiceType.CHAT_BROADCAST_GET_MESSAGES);
        packet.setField("lastUpdate", lastUpdate);
        packet.setField("type", ListConversation.getChatTypeConvert(chatType));
        packet.setField("broadcastId", broadcastId);
        PacketSenderThread.getInstance().send(packet);
    }

    public static void getListUserIdByChatSdkUserId(String chatSdkUserId, int purpose) {
        Packet packet = new Packet(ServiceType.LIST_USERINFO_BY_USERNAME);
        packet.setField("purpose", purpose);
        packet.setField("appId", ChatSdkClient.getAppId());
        JSONArray jsonArray = new JSONArray();
        jsonArray.put(chatSdkUserId);
        packet.setField("usernameList", jsonArray);
        PacketSenderThread.getInstance().send(packet);
    }

    public static void getListUserIdByChatSdkUserId(JSONArray jsonArray, int purpose) {
        Packet packet = new Packet(ServiceType.LIST_USERINFO_BY_USERNAME);
        packet.setField("purpose", purpose);
        packet.setField("appId", ChatSdkClient.getAppId());
        packet.setField("usernameList", jsonArray);
        PacketSenderThread.getInstance().send(packet);
    }

    public static void getListUserInfoByUserId(int userId, int purpose) {
        Packet packet = new Packet(ServiceType.LIST_USERINFO_BY_USERID);
        packet.setField("purpose", purpose);
        packet.setField("appId", ChatSdkClient.getAppId());
        JSONArray jsonArray = new JSONArray();
        jsonArray.put(userId);
        packet.setField("userIdList", jsonArray);
        PacketSenderThread.getInstance().send(packet);
    }

    //{"lastMsgCreated":1449292565434,"chatId":70600,"type":1}
    public static void seenMessages(List<IMMessage> messages, int chatId, long lastMsgCreated, int chatType) {
        Utils.log("+++++++++++++++++++seenMessageSize=" + messages.size());
        Packet packet = new Packet(ServiceType.SEEN_MESSAGES);
        packet.setField("lastMsgCreated", lastMsgCreated);
        packet.setField("chatId", chatId);
        JSONArray arrayMsg = new JSONArray();
        for (IMMessage message : messages) {
            if (message.getMsgId() == 0)
                continue;
            try {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("msgId", message.getMsgId());
                if (chatType == Constant.CHAT_TYPE_PRIVATE) {
                    jsonObject.put("sender", message.getFromUserId());
                } else {
                    jsonObject.put("sender", message.getSenderId());
                }
                arrayMsg.put(jsonObject);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        packet.setField("list", arrayMsg);
        packet.setField("type", ListConversation.getChatTypeConvert(chatType));
        PacketSenderThread.getInstance().send(packet);
    }

    //    SEEN_MESSAGE(153)
    //    Resquest: {"chatId":70599,"msgId":144989,"type":1,"senderId":1233}
    public static void seenMessage(int chatId, int msgId, int type, int senderId) {
        Packet packet = new Packet(ServiceType.SEEN_MESSAGE);
        packet.setField("chatId", chatId);
        packet.setField("msgId", msgId);
        packet.setField("type", ListConversation.getChatTypeConvert(type));
        packet.setField("senderId", senderId);
        PacketSenderThread.getInstance().send(packet);
    }

    //{"chatId":70599,"lastMsgCreated":1449881655383,"type":1,"list":[{"sender":70599,"msgId":1449881654}]}
    public static void deliveredMessage(List<IMMessage> messages, int chatId, long lastMsgCreated, int chatType) {
        Packet packet = new Packet(ServiceType.DELIVERED_MESSAGES);
        packet.setField("lastMsgCreated", lastMsgCreated);
        packet.setField("chatId", chatId);
        JSONArray arrayMsg = new JSONArray();
        for (IMMessage message : messages) {
            try {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("msgId", message.getMsgId());
                if (chatType == Constant.CHAT_TYPE_PRIVATE) {
                    jsonObject.put("sender", message.getFromUserId());
                } else {
                    jsonObject.put("sender", message.getSenderId());
                }
                arrayMsg.put(jsonObject);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        packet.setField("list", arrayMsg);
        packet.setField("type", ListConversation.getChatTypeConvert(chatType));
        PacketSenderThread.getInstance().send(packet);
    }

    // DELETE_CLOUD_CONVERSATION(171) {"chatId":70599,"lastTimeCreated":1449894536380,"type":1}
    public static void deleteConversation(int chatId, long lastTimeCreated, int type) {
        if (lastTimeCreated == 0)
            return;
        Packet packet = new Packet(ServiceType.DELETE_CLOUD_CONVERSATION);
        packet.setField("chatId", chatId);
        packet.setField("lastTimeCreated", lastTimeCreated);
        packet.setField("type", ListConversation.getChatTypeConvert(type));
        PacketSenderThread.getInstance().send(packet);

        //luu package nay lai de check
        Common.messageDb.insertPacket(packet);
    }

    //    DELETE_CLOUD_MESSAGE | DATA={"chatId":22,"msgId":97523584,"type":2}
    public static void deleteMessage(int chatId, int msgId, int type, int senderId) {
        Packet packet = new Packet(ServiceType.DELETE_CLOUD_MESSAGE);
        packet.setField("chatId", chatId);
        packet.setField("msgId", msgId);
        packet.setField("type", ListConversation.getChatTypeConvert(type));
        packet.setField("senderId", senderId);
        PacketSenderThread.getInstance().send(packet);

        //luu package nay lai de check
        Common.messageDb.insertPacket(packet);
    }

    //UPDATE_USER_INFO | DATA={"fullname":"Ten Da Update"}
    public static void updateInfo(String fullname) {
        Packet packet = new Packet(ServiceType.UPDATE_USER_INFO);
        packet.setField("fullname", fullname);
        PacketSenderThread.getInstance().send(packet);
    }

    public static void callStreamControl(int callId, int to, int type) {
        Packet packet = new Packet(ServiceType.CALL_STREAM_CONTROL);
        packet.setField("callId", callId);
        packet.setField("to", to);
        packet.setField("type", type);
        PacketSenderThread.getInstance().send(packet);
    }

    //    - Request: {"chatId":36010,"type":1,"addOrRemove":2}
//    - Response: {"r":0,"chatId":36010,"type":1,"addOrRemove":2}
//    - Note:
//            + addOrRemove: 1: add, 2: remove
//    + type: 1: private chat, 2: group chat
//    + r: 0: successful, 1: conversation not exists, 2: da add/remove roi, -1: system error, -2: addOrRemove is invalid
    public static void favoriteConversation(int chatId, int addOrRemove, int chattype) {
        Packet packet = new Packet(ServiceType.EDIT_FAVORITE_CONVERSATION);
        packet.setField("chatId", chatId);
        packet.setField("addOrRemove", addOrRemove);
        packet.setField("type", ListConversation.getChatTypeConvert(chattype));
        PacketSenderThread.getInstance().send(packet);

        //luu package nay lai de check
        Common.messageDb.insertPacket(packet);
    }

    public static void chargingGetBalance(int tmpId) {
        Packet packet = new Packet(ServiceType.CHARGING_GET_BALANCE);
        packet.setField("tmpId", tmpId);
        PacketSenderThread.getInstance().send(packet);
    }

    public static void buyBalance(String phonenumber, int money) {
        Packet packet = new Packet(ServiceType.CHARGING_TOPUP);
        packet.setField("amount", money);
        packet.setField("tmpId", 123);
        packet.setField("phoneNumber", phonenumber);
        PacketSenderThread.getInstance().send(packet);
    }

    //web rtc
    //{"to": 234, "callId": 2234567,"sdp":{sdp json}}
    public static void webRTCCallInvite(int to, int callId, JSONObject sdpJson, boolean hasVideo) {

        Packet packet = new Packet(ServiceType.WEBRTC_CALL_INVITE);
        packet.setField("to", to);
        packet.setField("callId", callId);
        packet.setField("sdp", sdpJson);
        if (hasVideo) {
            packet.setField("mediaType", 2);
        }
        PacketSenderThread.getInstance().send(packet);
    }

    //{"to": 234, "callId": 2234567,"status":200,"reason":2}   //reason: option
    public static void webRTCCallStatusChange(int to, int callId, int status) {
        if (ChatSdkClient.getInstance().getChatSdkCallListener() != null) {
            ChatSdkClient.getInstance().getChatSdkCallListener().onChangeStatus(callId, status);
        }
        Packet packet = new Packet(ServiceType.WEBRTC_CALL_STATUS_CHANGE);
        packet.setField("to", to);
        packet.setField("callId", callId);
        packet.setField("status", status);
        PacketSenderThread.getInstance().send(packet);
    }

    //{"to": 234, "callId": 2234567,"type":1,"data": {json}}
    //type = 1: sdp, type = 2: candidate
    public static void webRTCCallData(int to, int callId, int type, JSONObject dataJson) {
        Packet packet = new Packet(ServiceType.WEBRTC_CALL_DATA);
        packet.setField("to", to);
        packet.setField("callId", callId);
        packet.setField("type", type);
        packet.setField("data", dataJson);
        PacketSenderThread.getInstance().send(packet);
    }

    public static void webRTCCallOutInvite(String toPhonenumber, int callId) {
        try {
            Packet packet = new Packet(ServiceType.CALLOUT_WEBRTC_INFO);
            packet.setField("type", 1);
            JSONObject object = new JSONObject();
            object.put("from", Common.userId);
            object.put("toCalloutNumber", toPhonenumber);
            object.put("callId", callId);
            packet.setField("data", object);
            PacketSenderThread.getInstance().send(packet);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void webRTCCallOutDataSdp(JSONObject sdp) {
        try {
            Packet packet = new Packet(ServiceType.CALLOUT_WEBRTC_INFO);
            packet.setField("type", 2);
            JSONObject object = new JSONObject();
            object.put("from", Common.userId);
            JSONObject object1 = new JSONObject();
            object1.put("type", 1);
            object1.put("data", sdp);
            object.put("data", object1);
            packet.setField("data", object);
            PacketSenderThread.getInstance().send(packet);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void webRTCCallOutDataCandidate(JSONObject candidate) {
        try {
            Packet packet = new Packet(ServiceType.CALLOUT_WEBRTC_INFO);
            packet.setField("type", 2);
            JSONObject object = new JSONObject();
            object.put("from", Common.userId);
            JSONObject object1 = new JSONObject();
            object1.put("type", 2);
            object1.put("data", candidate);
            object.put("data", object1);
            packet.setField("data", object);
            PacketSenderThread.getInstance().send(packet);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void webRTCCallOutStopCall() {
        try {
            Packet packet = new Packet(ServiceType.CALLOUT_WEBRTC_INFO);
            packet.setField("type", 3);
            JSONObject object = new JSONObject();
            object.put("from", Common.userId);
            packet.setField("data", object);
            PacketSenderThread.getInstance().send(packet);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Chat Room
    public void getListRoom() {
        Packet packet = new Packet(ServiceType.LIST_ROOM);
        PacketSenderThread.getInstance().send(packet);
    }

    public static void joinRoom(int roomId) {
        Packet userInfoPacket = new Packet(ServiceType.JOIN_ROOM);
        userInfoPacket.setField(Constant.ROOM_ID, roomId);
        PacketSenderThread.getInstance().send(userInfoPacket);
    }

    public static void sendRequestLeaveRoom(int userId, int roomId) {
        Packet packet = new Packet(ServiceType.LEAVE_ROOM);
        packet.setField("userId", userId);
        packet.setField("room", roomId);
        PacketSenderThread.getInstance().send(packet);
    }

    public static void responseHaveMessageRoom(IMMessage imMessage) {
        Packet packet = new Packet(ServiceType.HAVE_MESSAGE_ROOM);
        PacketSenderThread.getInstance().send(packet);
    }

    //DATA={"fullname":"Nguyen A","message":{"fileName":"ios_file_img.jpg","width":960,"msgId":111101813,"type":1,"fileLength":0,"url":"http://chatsdk.com/api/public_html/file_upload/111101813_36206_ios_file_img.jpg","height":1280,"thumbnailUrl":""},"userId":36206,"room":7,"username":36206}
    public static void sendMessageRoom(IMMessage message, int roomId) {
        try {
            Packet packet = new Packet(ServiceType.MESSAGE_ROOM);
            packet.setMsgId(message.getMsgId());
            packet.setField("room", roomId);
            packet.setField("tmpId", message.getMsgId());
            JSONObject jsonObject = new JSONObject();
            if (message.getType() == Constant.TYPE_MESSAGE_SENT) {
                jsonObject.put("text", message.getText());
                jsonObject.put("type", Constant.TYPE_GROUP_MESSAGE);
                jsonObject.put("msgId", message.getMsgId());
                packet.setField("message", jsonObject);
            } else if (message.getType() == Constant.TYPE_FILE_SENT || message.getType() ==
                    Constant.TYPE_AUDIO_SENT || message.getType() == Constant.TYPE_PICTURE_SENT) {
                int type = 1;
                if (message.getType() == Constant.TYPE_PICTURE_SENT) {
                    type = 1;
                } else if (message.getType() == Constant.TYPE_AUDIO_SENT) {
                    type = 2;
                } else if (message.getType() == Constant.TYPE_FILE_SENT) {
                    type = 8;
                }
//                else if (message.getType() == Constant.TYPE_VIDEO_SEND) {
//                    type = 9;
//                }
                jsonObject.put("type", type);
                jsonObject.put("msgId", message.getMsgId());
                jsonObject.put("duration", message.getDuration());
                jsonObject.put("url", message.getFileUrl());
                jsonObject.put("fileName", message.getText());
                jsonObject.put("fileLength", message.getFileSize());
//                if(message.getType() == Constant.TYPE_VIDEO_SEND){
//                    jsonObject.put("thumbnailUrl", message.getThumbnailUrl());
//                }
                if (message.getType() == Constant.TYPE_PICTURE_SENT) {
                    BitmapFactory.Options options = new BitmapFactory.Options();
                    options.inJustDecodeBounds = true;
                    BitmapFactory.decodeFile(message.getPath(), options);
                    jsonObject.put("width", options.outWidth);
                    jsonObject.put("height", options.outHeight);
                }
                packet.setField("message", jsonObject);
            } else if (message.getType() == Constant.TYPE_STICKER_SENT) {
                jsonObject.put("catId", message.getStickerCategory());
                jsonObject.put("imgName", message.getStickerName());
                jsonObject.put("type", Constant.TYPE_GROUP_STICKER);
                jsonObject.put("url", Constant.URL_STICKER + +message.getStickerCategory() + "/" + message.getStickerName());
                jsonObject.put("msgId", message.getMsgId());
                packet.setField("message", jsonObject);
            } else if (message.getType() == Constant.TYPE_LOCATION_SENT) {
                jsonObject.put("latt", Double.parseDouble(message.getLatitude()));
                jsonObject.put("long", Double.parseDouble(message.getLongitude()));
                jsonObject.put("addr", message.getAddress());
                jsonObject.put("type", Constant.TYPE_GROUP_LOCATION);
                jsonObject.put("msgId", message.getMsgId());
                packet.setField("message", jsonObject);
            }
            PacketSenderThread.getInstance().send(packet);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void applicationStateChange(int state) {
        Packet packet = new Packet(ServiceType.APPLICATION_CHANGE_STATE);
        packet.setField("state", state);
        PacketSenderThread.getInstance().send(packet);
    }

    //-----------------Broadcast--------------------
    public static void sendCreateBroadcast(String broadcastName, List<Integer> userIds) {
        Packet packet = new Packet(ServiceType.CHAT_BROADCAST_CREATE_LIST);
        JSONArray jsonMembers = new JSONArray(userIds);
        packet.setField(Constant.ChatGroup.Data.GROUP_MEMBER, jsonMembers);
        packet.setField(Constant.ChatGroup.Data.GROUP_NAME, broadcastName);
        packet.setField("msgId", Common.messageId += userIds.size());
        PacketSenderThread.getInstance().send(packet);
    }

    public void getListBroadcast(long lastUpdate) {
        Packet packet = new Packet(ServiceType.CHAT_BROADCAST_GET_LIST);
        PacketSenderThread.getInstance().send(packet);
        packet.setField("lastUpdate", lastUpdate);
        System.out.print("getListBroadcast: " + packet.toString() + "\n");
    }

    public static void sendRequestRenameBroadcast(int broadcastId, String newName) {
        Packet packet = new Packet(ServiceType.CHAT_BROADCAST_EDIT_LIST);
        packet.setField("id", broadcastId);
        packet.setField(Constant.NAME, newName);
        PacketSenderThread.getInstance().send(packet);
        System.out.print("sendRequestRenameBroadcast: " + packet.toString() + "\n");
    }

    public static void sendRequestEditBroadcast(int broadcastId, String newName, List<Integer> addUserIds, List<Integer> removeUserIds, int msgId) {
        Packet packet = new Packet(ServiceType.CHAT_BROADCAST_EDIT_LIST);
        JSONArray jsonMembers = new JSONArray(addUserIds);
        packet.setField("addUsers", jsonMembers);
        packet.setField("id", broadcastId);
        packet.setField(Constant.NAME, newName);
        JSONArray jsonRemoveMembers = new JSONArray(removeUserIds);
        packet.setField("removeUsers", jsonRemoveMembers);
        packet.setField("msgId", msgId);
        PacketSenderThread.getInstance().send(packet);
        System.out.print("sendInviteChatBroadcast: " + packet.toString());
    }

    public void sendMessageBroadcast(IMMessage imMessage, int broadcastId, int type) {
        Packet packet = new Packet(ServiceType.MESSAGE_BROADCAST);
        packet.setField("broadcast", broadcastId);
        packet.setField("type", type);
        packet.setField(Constant.ChatGroup.Data.GROUP_MSG, imMessage.getText());
        packet.setField(Constant.ChatGroup.Data.GROUP_MSG_ID, imMessage.getMsgId());
        sendPacketMessage(imMessage, packet);
    }

    public void sendFileToBroadcast(IMMessage imMessage, String name, int length, String strUrl, int type, String groupname) {
        Packet packet = new Packet(ServiceType.MESSAGE_BROADCAST);
        packet.setField("broadcast", imMessage.getToUserId());
        packet.setField("msgId", imMessage.getMsgId());
        packet.setField("type", type);
        packet.setField("duration", imMessage.getDuration());
        packet.setField("url", strUrl);
        packet.setField("fileName", name);
        packet.setField("fileLength", length);
        packet.setField("msgSenderId", imMessage.getForwardFromId());
        packet.setField("groupName", groupname);
        packet.setField("thumbnailUrl", imMessage.getThumbnailUrl());
        //check image thi gui them width va height
        if (type == 1) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(imMessage.getPath(), options);
            packet.setField("width", options.outWidth);
            packet.setField("height", options.outHeight);
        }
        packet.setMsgId(imMessage.getMsgId());
        sendPacketMessage(imMessage, packet);
    }

    public void sendStickerToBroadcast(IMMessage imMessage, int cateId, String name, String groupname, int width, int height) {
        Packet packet = new Packet(ServiceType.MESSAGE_BROADCAST);
        packet.setField("broadcast", imMessage.getToUserId());
        packet.setField(Constant.ChatGroup.Data.GROUP_MSG_ID, imMessage.getMsgId());
        packet.setField(Constant.ChatGroup.Data.GROUP_TYPE, Constant.TYPE_GROUP_STICKER);
        packet.setField(Constant.ChatGroup.Data.GROUP_CATID, cateId);
        packet.setField(Constant.ChatGroup.Data.GROUP_IMGNAME, name);
        packet.setField(Constant.ChatGroup.Data.GROUP_URL, Constant.URL_STICKER + cateId + "/" + name);
        packet.setField(Constant.ChatGroup.Data.GROUP_MSG_ID, imMessage.getMsgId());
        packet.setMsgId(imMessage.getMsgId());
        packet.setField("groupName", groupname);
        packet.setField("width", width);
        packet.setField("height", height);
        sendPacketMessage(imMessage, packet);
    }

    public void sendLocationToBroadcast(IMMessage imMessage, String groupname) {
        Packet packet = new Packet(ServiceType.MESSAGE_BROADCAST);
        packet.setField("broadcast", imMessage.getToUserId());
        packet.setField(Constant.ChatGroup.Data.GROUP_MSG_ID, imMessage.getMsgId());
        packet.setField(Constant.ChatGroup.Data.GROUP_LAT, Double.parseDouble(imMessage.getLatitude()));
        packet.setField(Constant.ChatGroup.Data.GROUP_LONG, Double.parseDouble(imMessage.getLongitude()));
        packet.setField(Constant.ChatGroup.Data.GROUP_ADDR, imMessage.getAddress());
        packet.setField(Constant.ChatGroup.Data.GROUP_TYPE, Constant.TYPE_GROUP_LOCATION);
        packet.setMsgId(imMessage.getMsgId());
        packet.setField("groupName", groupname);
        sendPacketMessage(imMessage, packet);
    }

    public void requestDeleteBroadcast(int broadcastId) {
        Packet packet = new Packet(ServiceType.CHAT_BROADCAST_DELETE_LIST);
        PacketSenderThread.getInstance().send(packet);
        packet.setField("broadcastId", broadcastId);
        PacketSenderThread.getInstance().send(packet);
    }

    public static void getListFile(long lastCreated) {
        Packet packet = new Packet(ServiceType.LIST_MODIFIED_MESSAGES_FILES);
        packet.setField("lastCreated", lastCreated);
        PacketSenderThread.getInstance().send(packet);
    }

    public static void chargingMobigo(String phoneNumber) {
        Packet packet = new Packet(ServiceType.REGISTER_SERVICE_MOBIGO);
        packet.setField("phoneNumber", phoneNumber);
        PacketSenderThread.getInstance().send(packet);
    }

    public static void unServiceMobigo() {
        Packet packet = new Packet(ServiceType.UNREGISTER_SERVICE_MOBIGO);
        PacketSenderThread.getInstance().send(packet);
    }

    public static void checkServiceMobigo() {
        Packet packet = new Packet(ServiceType.CHECK_SERVICE_MOBIGO);
        PacketSenderThread.getInstance().send(packet);
    }

    // callout moi
    public static void startCallOut(String phoneNumber, int callId, String numberFrom) {
        Packet packet = new Packet(ServiceType.CALLOUT_FREESWITCH_START);
        packet.setField("to", phoneNumber);
        packet.setField("callId", callId);
        if (numberFrom != null && numberFrom.length() > 0)
            packet.setField("from", numberFrom);
        PacketSenderThread.getInstance().send(packet);
    }

    public static void sendDataCallOut(String phoneNumber, int callId, String sdp_cadidate) {
        Packet packetSend = new Packet(ServiceType.CALLOUT_FREESWITCH_DATA);
        packetSend.setField("to", phoneNumber);
        packetSend.setField("callId", callId);
        packetSend.setField("sdp_candidate", sdp_cadidate);
        PacketSenderThread.getInstance().send(packetSend);
    }

    public static void stopCallOut(String phoneNumber, int callId) {
        Packet packet = new Packet(ServiceType.CALLOUT_FREESWITCH_STOP);
        packet.setField("to", phoneNumber);
        packet.setField("callId", callId);
        PacketSenderThread.getInstance().send(packet);
    }

    public static void changeStatusCallIn(int callId, String phoneNumber, String destination,
                                          int code, int callType, String sdp_can) {
        Packet packet = new Packet(ServiceType.CALLIN_STATE_CHANGE);
        packet.setField("callId", callId);
        packet.setField("phonenumber", phoneNumber);
        packet.setField("destination", destination);
        packet.setField("code", code);
        packet.setField("callType", callType);
        packet.setField("sdp_candidate", sdp_can);
        PacketSenderThread.getInstance().send(packet);
    }

    public static void getCallLogList() {
        Packet packet = new Packet(ServiceType.CALL_LOG_LIST);
        PacketSenderThread.getInstance().send(packet);
    }
}
