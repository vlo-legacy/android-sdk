package com.chatsdk.network.worker;


import com.chatsdk.ChatSdkClient;
import com.chatsdk.ChatSdkConversation;
import com.chatsdk.R;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DateTimeUtils;
import com.chatsdk.common.PrefUtils;
import com.chatsdk.common.Utils;
import com.chatsdk.common.WaitForUserInfoPacket;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.Group;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.group.MakeChatGroupNotification;
import com.chatsdk.service.NotifyService;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * tantn
 * //LIST_MODIFIED_CONVERSATIONS |
 * DATA={"done":1, "list":
 * [{"muted":0,"ownerId":35649,"name":"","unread":0,"avatar":"","type":1,"chatId":35668,
 * "lastMsg":
 * {"sender":35649,"status":2,"serviceType":5,"msg":"Chán", "created":1449306884}},
 * "modified":1449306483]}
 *
 * type: 1 private, 2 group
 * chatId: userId/getGroupIdOfSupport
 * status: 1tich, 2 tich (sent/dilivery/seen...)
 */
public class ListConversation extends ProcessorBase {
    public static Map<String, Integer> mapPacketConversation = new HashMap<>();//0: processing

    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            int done = packet.optFieldInt("done", 0);
            ArrayList<Conversation> conversations = new ArrayList<>();
            JSONArray arrayListConversation = (JSONArray) packet.getField("list");
            long modifiedLast = 0;
            if (arrayListConversation.length() > 1)
                Common.numConversation = Common.numConversation + arrayListConversation.length();
            int lastChatId = 0, lastChatType = 0;
            for (int i = 0; i < arrayListConversation.length(); i++) {
                JSONObject obConversation = arrayListConversation.getJSONObject(i);

                Utils.log("+++++Test conversation: " + obConversation.toString());
                int muted = obConversation.optInt("muted");
                String name = obConversation.optString("name");
                int unread = obConversation.optInt("unread");
                if (unread < 0) unread = 0;
                String avatar = obConversation.optString("avatar");
                int chatType = getChatType(obConversation.optInt("type", 0));
                int chatId = obConversation.getInt("chatId");
                long modified = obConversation.optLong("modified", 0);
                int favorite = obConversation.optInt("favorite");
                JSONObject obLastMsg = obConversation.optJSONObject("lastMsg");
                if (obLastMsg == null) {
                    if (i == arrayListConversation.length() - 1) {
                        WaitForUserInfoPacket.putConversationPacket();
                    }
                    continue;
                }
                int senderId = obLastMsg.getInt("sender");
                int state = obLastMsg.getInt("status");
                state = getState(state, Common.userId);
                int serviceType = obLastMsg.getInt("serviceType");
                int msgType = obLastMsg.optInt("msgType", 0);
                serviceType = getServiceType(serviceType, senderId, chatType, msgType);
                String msg = obLastMsg.optString("msg");
                long created = obLastMsg.getLong("created");
                int msgId = obLastMsg.optInt("msgId");

                if ((chatId == 383 && chatType == 3) || (chatId == 1350 && chatType == 3)) {
                    if (i == arrayListConversation.length() - 1) {
                        WaitForUserInfoPacket.putConversationPacket();
                    }
                    continue;//thang nay k hieu sao loi, de check sau
                }
                mapPacketConversation.put(chatId + "_" + chatType, 0);

                //check xem co du het thong tin user chua
                //chatId
                if (chatType == Constant.CHAT_TYPE_PRIVATE) {
                    AzContact contact = UserManager.getInstance().getContactUserId(chatId);
                    if (contact == null) {
                        //tao ban tin packet nho
                        Packet packetQueue = new Packet(packet);
                        JSONArray arrayListConversationQueue = new JSONArray();
                        arrayListConversationQueue.put(obConversation);
                        packetQueue.setField("list", arrayListConversationQueue);
                        packetQueue.setField("getListMessage", 0);
                        WaitForUserInfoPacket.addConversationPacket(chatId, packetQueue);
                        if (i == arrayListConversation.length() - 1) {
                            WaitForUserInfoPacket.putConversationPacket();
                        }
                        continue;
                    }
                    name = contact.getName();
                    avatar = contact.getAvatar();
                } else if (chatType == Constant.CHAT_TYPE_GROUP) {
                    //tao ban tin packet nho
                    Packet packetQueue = new Packet(packet);
                    JSONArray arrayListConversationQueue = new JSONArray();
                    arrayListConversationQueue.put(obConversation);
                    packetQueue.setField("list", arrayListConversationQueue);
                    packetQueue.setField("getListMessage", 0);
                    if (!MakeChatGroupNotification.checkAndGetGroupInfo(chatId, packetQueue)) {
                        if (i == arrayListConversation.length() - 1) {
                            WaitForUserInfoPacket.putConversationPacket();
                        }
                        continue;
                    }
                    Group group = Common.userDb.getGroupByGroupId(chatId);
                    name = group.getGroupName();
                    avatar = group.getAvatarSmall();
                }

                //check sender
                AzContact sender = UserManager.getInstance().getContactUserId(senderId);
                if (sender == null) {
                    //tao ban tin packet nho
                    Packet packetQueue = new Packet(packet);
                    JSONArray arrayListConversationQueue = new JSONArray();
                    arrayListConversationQueue.put(obConversation);
                    packetQueue.setField("list", arrayListConversationQueue);
                    packetQueue.setField("getListMessage", 0);
                    WaitForUserInfoPacket.addConversationPacket(senderId, packetQueue);
                    if (i == arrayListConversation.length() - 1) {
                        WaitForUserInfoPacket.putConversationPacket();
                    }
                    continue;
                }

                if (i == arrayListConversation.length() - 1) {
                    WaitForUserInfoPacket.putConversationPacket();
                }

                Conversation conversation = new Conversation();
                conversation.setUserId(chatId);
                conversation.setChatType(chatType);
                if (state == Constant.MESSAGE_DELETED) {
                    msg = Common.context.getString(R.string.chatsdk_msg_deleted_text);
                }
                if (chatType == Constant.CHAT_TYPE_GROUP) {
                    conversation.setGroupId(chatId);
                    conversation.setText(sender.getName() + ": " + msg);
                } else {
                    conversation.setText(msg);
                }
                conversation.setName(name);
                conversation.setAvatar(avatar);
                conversation.setState(state);
                conversation.setType(serviceType);
                conversation.setTotalUnread(unread);
                Date date = new Date(created);
                conversation.setDatetime(DateTimeUtils.getStringTime(date));
                conversation.setShortDate(Utils.getConversationTime(conversation.getDatetime(), Common.context));
                conversation.setMsgType(senderId == Common.userId ? 1 : 2);
                conversation.setModified(modified);
                conversation.setFavorite(favorite);
                conversation.setLastMsgId(msgId);
                if (serviceType == Constant.TYPE_STICKER_INCOME || serviceType == Constant.TYPE_STICKER_SENT) {
                    if (chatType == Constant.CHAT_TYPE_GROUP)
                        conversation.setText(sender.getName() + ": " + Common.context.getString(R.string.chatsdk_sticker));
                    else
                        conversation.setText(Common.context.getString(R.string.chatsdk_sticker));
                } else if (serviceType == Constant.TYPE_AUDIO_SENT || serviceType == Constant.TYPE_AUDIO_URL) {
                    if (chatType == Constant.CHAT_TYPE_GROUP)
                        conversation.setText(sender.getName() + ": " + Common.context.getString(R.string.chatsdk_audio_message));
                    else
                        conversation.setText(Common.context.getString(R.string.chatsdk_audio_message));
                } else if (serviceType == Constant.TYPE_LOCATION_SENT || serviceType == Constant.TYPE_LOCATION_INCOME) {
                    if (chatType == Constant.CHAT_TYPE_GROUP)
                        conversation.setText(sender.getName() + ": " + Common.context.getString(R.string.chatsdk_location));
                    else
                        conversation.setText(Common.context.getString(R.string.chatsdk_location));
                } else if (serviceType == Constant.TYPE_PICTURE_URL || serviceType == Constant.TYPE_PICTURE_SENT) {
                    if (chatType == Constant.CHAT_TYPE_GROUP)
                        conversation.setText(sender.getName() + ": " + Common.context.getString(R.string.chatsdk_photo_message));
                    else
                        conversation.setText(Common.context.getString(R.string.chatsdk_photo_message));
                } else if (serviceType == Constant.TYPE_FILE_INCOME || serviceType == Constant.TYPE_FILE_SENT) {
                    if (chatType == Constant.CHAT_TYPE_GROUP) {
                        if (msg != null && msg.length() > 0)
                            conversation.setText(sender.getName() + ": " + msg);
                        else
                            conversation.setText(sender.getName() + ": " + Common.context.getString(R.string.chatsdk_file_message));
                    } else {
                        if (msg != null && msg.length() > 0)
                            conversation.setText(msg);
                        else
                            conversation.setText(Common.context.getString(R.string.chatsdk_file_message));
                    }
                } else if (serviceType == Constant.TYPE_NOTIFICATION) {
                    conversation.setText(Common.context.getString(R.string.chatsdk_notification));
                }
                Conversation conversation1 = Common.messageDb.getConversationByUserId(chatId, chatType);
                if (conversation1 == null) {
                    int id = Common.messageDb.insertConversation(conversation);
                    conversation.setId(id);
                } else if (conversation.getModified() > conversation1.getModified()) {//update
                    conversation.setId(conversation1.getId());
                    conversation.setModifiedMsg(conversation1.getModifiedMsg());
                    if (msgId == 0)
                        conversation.setLastMsgId(conversation1.getLastMsgId());
                    Common.messageDb.updateConversation(conversation);
                }
                conversations.add(conversation);

                if (modified > modifiedLast)
                    modifiedLast = modified;

                mapPacketConversation.remove(chatId + "_" + chatType);
            }

            if (conversations.size() > 0 || arrayListConversation.length() == 0) {
                NotifyService.notifyGetListConversationComplete(done, conversations);
                if (ChatSdkClient.getInstance().getChatSdkSyncConversationListener() != null) {
                    List<ChatSdkConversation> chatSdkConversations = new ArrayList<>();
                    for (Conversation conversation : conversations) {
                        ChatSdkConversation chatSdkConversation = Utils.gen(conversation);
                        chatSdkConversations.add(chatSdkConversation);
                    }
                    ChatSdkClient.getInstance().getChatSdkSyncConversationListener().onUpdateConversations(chatSdkConversations);
                }
            }

            long currentModifiedLast = PrefUtils.getLong(Constant.PREF_LAST_UPDATE_CONVERSATION, 0);
            if (currentModifiedLast == 0 || modifiedLast > currentModifiedLast) {
                PrefUtils.putLong(Constant.PREF_LAST_UPDATE_CONVERSATION, modifiedLast);
            }
            String str = "";
            for (Map.Entry entry : mapPacketConversation.entrySet()) {
                str = str + entry.getKey();
            }
            Utils.log("+++++++++++++TTTTTTT=" + str);
            if (mapPacketConversation.size() == 0) {
                //check conversation cuoi cung
                Common.appStatus = Constant.APP_STATUS_UPDATING_COMPLETE;
                NotifyService.notifyAppStatus();

                if (ChatSdkClient.getInstance().getAppStatusListener() != null) {
                    ChatSdkClient.getInstance().getAppStatusListener().onAppStatus(Constant.APP_STATUS_UPDATING_COMPLETE, "Updating list chat complete");
                }

                if (ChatSdkClient.getInstance().getCountNotifyListener() != null) {
                    ChatSdkClient.getInstance().getCountNotifyListener().onUpdateCountNotify(Common.messageDb.getCountMessageUnread());
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public static boolean isSendGetListMessageRead = false;

    /**
     * @param serviceType: text, image, ...
     * @param fromId:      = Common.userId la sent msg
     * @return
     */
    public static int getServiceType(int serviceType, int fromId, int type, int msgType) {
        switch (serviceType) {
            case 5:
                if (fromId == Common.userId)
                    return Constant.TYPE_MESSAGE_SENT;
                else return Constant.TYPE_MESSAGE_INCOME;
            case 121:
                if (msgType == 1) {
                    if (fromId == Common.userId)
                        return Constant.TYPE_PICTURE_SENT;
                    else return Constant.TYPE_PICTURE_URL;
                } else if (msgType == 2) {
                    if (fromId == Common.userId)
                        return Constant.TYPE_AUDIO_SENT;
                    else return Constant.TYPE_AUDIO_URL;
                } else if (msgType == 8 || msgType == 9) {
                    if (fromId == Common.userId)
                        return Constant.TYPE_FILE_SENT;
                    else return Constant.TYPE_FILE_INCOME;
                }
//                else if(msgType == 9){
//                    if (fromId == Common.userId)
//                        return Constant.TYPE_VIDEO_SEND;
//                    else return Constant.TYPE_VIDEO_INCOME;
//                }
            case 104:
                if (fromId == Common.userId)
                    return Constant.TYPE_STICKER_SENT;
                else return Constant.TYPE_STICKER_INCOME;
            case 113:
                if (fromId == Common.userId)
                    return Constant.TYPE_LOCATION_SENT;
                else return Constant.TYPE_LOCATION_INCOME;
            case 146://cua thang group
            case 155: {//broadcast
                if (msgType == Constant.TYPE_GROUP_MESSAGE) {
                    if (fromId == Common.userId)
                        return Constant.TYPE_MESSAGE_SENT;
                    else return Constant.TYPE_MESSAGE_INCOME;
                } else if (msgType == Constant.TYPE_GROUP_STICKER) {
                    if (fromId == Common.userId)
                        return Constant.TYPE_STICKER_SENT;
                    else return Constant.TYPE_STICKER_INCOME;
                } else if (msgType == Constant.TYPE_GROUP_IMAGE) {
                    if (fromId == Common.userId)
                        return Constant.TYPE_PICTURE_SENT;
                    else return Constant.TYPE_PICTURE_URL;
                } else if (msgType == Constant.TYPE_GROUP_FILE ||
                        msgType == Constant.TYPE_GROUP_VIDEO) {
                    if (fromId == Common.userId)
                        return Constant.TYPE_FILE_SENT;
                    else return Constant.TYPE_FILE_INCOME;
                } else if (msgType == Constant.TYPE_GROUP_LOCATION) {
                    if (fromId == Common.userId)
                        return Constant.TYPE_LOCATION_SENT;
                    else return Constant.TYPE_LOCATION_INCOME;
                } else if (msgType == Constant.TYPE_GROUP_VOICE) {
                    if (fromId == Common.userId)
                        return Constant.TYPE_AUDIO_SENT;
                    else return Constant.TYPE_AUDIO_URL;
                }
            }
            break;
            case 143://ban tin notify group
            case 0://ban tin notify broadcast
                return Constant.TYPE_NOTIFICATION;
        }
        return Constant.TYPE_NOTIFICATION;
    }


    public static int getState(int state, int senderId) {
        if (senderId == Common.userId) {
            switch (state) {
                case 0:
                    return 1;
                case 1:
                    return 2;
                case 2:
                    return 3;
                case 3:
                    return 3;
                case 4:
                    return 5;
                case 6:
                    return -2;//cancel message
            }
        } else {//receiver msg
            switch (state) {
                case 6:
                    return Constant.MESSAGE_DELETED;
                case 3:
                    return Constant.MESSAGE_READ;
                default:
                    return Constant.MESSAGE_UNREAD;
            }
        }
        return 0;
    }

    //chatType private/group
    public static int getChatType(int chatType) {
        if (chatType == 1) {//private
            chatType = Constant.CHAT_TYPE_PRIVATE;
        } else if (chatType == 2) {
            chatType = Constant.CHAT_TYPE_GROUP;
        } else if (chatType == 3) {
            chatType = Constant.CHAT_TYPE_BROADCAST;
        } else if (chatType == 4) {
            chatType = Constant.CHAT_TYPE_GROUP;
        }
        return chatType;
    }

    public static int getChatTypeConvert(int chatType) {
        if (chatType == Constant.CHAT_TYPE_GROUP)
            return 2;
        else if (chatType == Constant.CHAT_TYPE_PRIVATE)
            return 1;
        else if (chatType == Constant.CHAT_TYPE_BROADCAST)
            return 3;
        return chatType;
    }
}
