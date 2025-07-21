package com.chatsdk.network.worker;

import com.chatsdk.AzStackClient;
import com.chatsdk.AzStackMessage;
import com.chatsdk.R;
import com.chatsdk.business.SendPacketBusiness;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DateTimeUtils;
import com.chatsdk.common.Utils;
import com.chatsdk.common.WaitForUserInfoPacket;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.Group;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;
import com.chatsdk.network.worker.group.MakeChatGroupNotification;
import com.chatsdk.service.GroupNotifyService;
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
 * LIST_MODIFIED_MESSAGES | DATA=
 * {"done":1,"list":[
 * {"status":2,"created":1449471695810,"receiverId":35668,"msgId":54888425,"senderId":35649,"serviceType":5,"msg":"Alo","deleted":0,"modified":1449474752804},
 * {"status":2,"created":1449454484330,"receiverId":35668,"msgId":54871220,"senderId":35649,"serviceType":5,"msg":"Test","deleted":0,"modified":1449474752802},
 * {"status":2,"created":1449316158096,"receiverId":35668,"msgId":54732838,"senderId":35649,"serviceType":5,"msg":"Hehe","deleted":0,"modified":1449316173587},
 * {"status":2,"created":1449313940816,"receiverId":35668,"msgId":54730643,"senderId":35649,"serviceType":5,"msg":"Kekeek","deleted":0,"modified":1449313940878},
 * {"status":2,"created":1449313938963,"receiverId":35668,"msgId":54730642,"senderId":35649,"serviceType":5,"msg":"Hehehe","deleted":0,"modified":1449313939195},
 * {"status":2,"created":1449305980586,"receiverId":35668,"msgId":54722691,"senderId":35649,"serviceType":5,"msg":"Chán","deleted":0,"modified":1449305980739},
 * {"status":2,"created":1449305068898,"receiverId":35668,"msgId":54721790,"senderId":35649,"serviceType":5,"msg":"Hehe","deleted":0,"modified":1449305069032},
 * {"status":2,"created":1449304442518,"receiverId":35668,"msgId":54721158,"senderId":35649,"serviceType":5,"msg":"Gehe","deleted":0,"modified":1449304442660},
 * {"status":2,"created":1449304432488,"receiverId":35668,"msgId":54721157,"senderId":35649,"serviceType":5,"msg":"Kkkk","deleted":0,"modified":1449304432628},
 * {"status":2,"created":1449304428844,"receiverId":35668,"msgId":54721156,"senderId":35649,"serviceType":5,"msg":"Tttt","deleted":0,"modified":1449304428953}
 * ],"type":1,"chatId":35668}
 *
 * type: =1 private, =2 group
 * chatId: =userId/getGroupIdOfSupport
 * status: 1tich, 2 tich (sent/dilivery/seen...)
 */
public class ListMessage extends ProcessorBase {
    public static Map<String, Map<Integer, Packet>> mapPacketMessage = new HashMap<>();
    public static Map<Integer, Long> mapLastMsgUnread = new HashMap<>();
    public static Map<Integer, Long> mapLastModifiedGroupInfo = new HashMap<>();

    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        handlerPacketMessage(packet, Constant.MESSAGE_READ);
    }

    public static void addToMapPacketMessage(Packet packet, String mapId, int packetMessageId) {
        Map<Integer, Packet> mapPacket = mapPacketMessage.get(mapId);
        if (mapPacket == null)
            mapPacket = new HashMap<>();
        mapPacket.put(Integer.valueOf(packetMessageId), packet);
    }

    public static void handlerPacketMessage(Packet packet, int readUnread) {
        try {
            boolean isChangeInfo = false;
            int packetMessageId = 0;
            long maxCreated = 0;
            int page = packet.optFieldInt("page", 0);
            int done = packet.optFieldInt("done", 0);
            int chatType = packet.getFieldInt("type");
            chatType = ListConversation.getChatType(chatType);
            int conversationId = packet.getFieldInt("chatId");
            JSONArray arrayListMessage = (JSONArray) packet.getField("list");
            ArrayList<IMMessage> messages = new ArrayList<>();
            ArrayList<IMMessage> unReadMessages = new ArrayList<>();
            List<IMMessage> insertMessages = new ArrayList<>();
            long lastMsgUnreadCreated = 0;//dung cho ban tin delivery
            long maxModifiedMsg = 0;
            for (int i = 0; i < arrayListMessage.length(); i++) {
                double duration = 0;
                String text = "";
                int fileLength = 0;//file
                String fileName = "";//file
                String url = "";//file//sticker
                String imgName = "";//sticker
                int catId = 0;//sticker
                String latOrWidth = "", lngOrHeight = "";
                String thumbVideo = "";

                JSONObject obMessage = arrayListMessage.getJSONObject(i);
                long created = obMessage.getLong("created");
                int receiverId = obMessage.optInt("receiverId");
                int msgId = obMessage.getInt("msgId");
                if (i == 0)
                    packetMessageId = msgId;
                int senderId = obMessage.getInt("senderId");
                int fromId = obMessage.optInt("from");
                int type = obMessage.optInt("type", 0);
                int serviceType = obMessage.getInt("serviceType");
                int state = obMessage.getInt("status");
                if (state == 6) {//delete message
                    state = Constant.MESSAGE_DELETED;
                    if (senderId == Common.userId) {
                        serviceType = Constant.TYPE_MESSAGE_SENT;
                    } else {
                        serviceType = Constant.TYPE_MESSAGE_INCOME;
                    }
                } else {
                    state = ListConversation.getState(state, senderId);
                    serviceType = ListConversation.getServiceType(serviceType, senderId, chatType, type);
                }
                int deleted = obMessage.optInt("deleted", 0);
                long modified = obMessage.optLong("modified");
                int broadcastId = obMessage.optInt("broadcast", 0);
                if (modified > maxModifiedMsg)
                    maxModifiedMsg = modified;

                String name = "";
                //check xem thang receiverId vs senderId da co chua
                if (chatType == Constant.CHAT_TYPE_GROUP) {//receiverid luon la group
                    //chattype group thi thang receiver luon la group
                    if (!MakeChatGroupNotification.checkAndGetGroupInfo(receiverId, packet)) {
                        addToMapPacketMessage(packet, chatType + "_" + conversationId, packetMessageId);
                        return;
                    }
                    //check thang senderId
                    if (senderId != Common.userId) {
                        AzContact contact = UserManager.getInstance().getContactUserId(senderId);
                        if (contact == null) {
                            WaitForUserInfoPacket.put(senderId, packet);
                            addToMapPacketMessage(packet, chatType + "_" + conversationId, packetMessageId);
                            return;
                        }
                    }
                } else if (chatType == Constant.CHAT_TYPE_PRIVATE) {
                    int checkId = senderId == Common.userId ? receiverId : senderId;
                    AzContact contact = UserManager.getInstance().getContactUserId(checkId);
                    if (contact == null) {
                        WaitForUserInfoPacket.put(checkId, packet);
                        addToMapPacketMessage(packet, chatType + "_" + conversationId, packetMessageId);
                        return;
                    }
                    name = contact.getName();
                } else if (chatType == Constant.CHAT_TYPE_BROADCAST) {
                    //nothing
                    //senderId luon la minh
                }

                switch (serviceType) {
                    case Constant.TYPE_MESSAGE_SENT:
                    case Constant.TYPE_MESSAGE_INCOME: {
                        text = obMessage.optString("msg");
                        if (state == Constant.MESSAGE_DELETED) {
                            text = Common.context.getString(R.string.chatsdk_msg_deleted_text);
                        }
                    }
                    break;
                    case Constant.TYPE_PICTURE_SENT:
                    case Constant.TYPE_PICTURE_URL: {
                        fileLength = obMessage.optInt("fileLength");
                        fileName = obMessage.optString("fileName");
                        url = obMessage.optString("url");
                        latOrWidth = obMessage.optString("width");
                        lngOrHeight = obMessage.optString("height");
                    }
                    break;
                    case Constant.TYPE_STICKER_SENT:
                    case Constant.TYPE_STICKER_INCOME: {
                        imgName = obMessage.optString("imgName");
                        catId = obMessage.optInt("catId");
                        url = obMessage.optString("url");
                    }
                    break;
                    case Constant.TYPE_AUDIO_SENT:
                    case Constant.TYPE_AUDIO_URL: {
                        duration = obMessage.optDouble("duration");
                        fileLength = obMessage.optInt("fileLength");
                        fileName = obMessage.optString("fileName");
                        url = obMessage.optString("url");
                    }
                    break;
                    case Constant.TYPE_FILE_SENT:
                    case Constant.TYPE_FILE_INCOME: {
                        url = obMessage.optString("url");
                        fileLength = obMessage.optInt("fileLength");
                        fileName = obMessage.optString("fileName");
                    }
                    break;
//                    case Constant.TYPE_VIDEO_SEND:
//                    case Constant.TYPE_VIDEO_INCOME: {
//                        url = obMessage.optString("url");
//                        fileLength = obMessage.optInt("fileLength");
//                        fileName = obMessage.optString("fileName");
//                        thumbVideo = obMessage.optString("thumbnailUrl");
//                        Log.e("listMessage", thumbVideo+"");
//                    }
//                    break;
                    case Constant.TYPE_LOCATION_SENT:
                    case Constant.TYPE_LOCATION_INCOME: {
                        text = obMessage.optString("addr");
                        latOrWidth = obMessage.optString("lat");
                        lngOrHeight = obMessage.optString("long");
                    }
                    break;
                    case Constant.TYPE_NOTIFICATION: {
//                        {"created":1449719674965,"receiverId":58,"status":0,"admin":31854,"name":"GroupTest","msgId":0,"adminFullname":"huydn","senderId":31854,"group":58,"serviceType":143,"deleted":0,"members":[31854,35649,34431,35668,31854],"modified":1449719674965}
                        int notifyServiceType = obMessage.getInt("serviceType");
                        if (notifyServiceType == ServiceType.CHAT_GROUP_JOIN_PUBLIC.getValue()) {
//                            "serviceType":197,"created":1468051715274,"msgId":1468051716,"admin":86053,"avatar":"","senderId":147405,"receiverId":1107,"deleted":0,"name":"general","modified":1468051716916,"from":147405,"status":3,"group":1107}
                            long time = obMessage.optLong("created");
                            boolean isLastModified = false;
                            if (mapLastModifiedGroupInfo.containsKey(Integer.valueOf(conversationId)) && mapLastModifiedGroupInfo.get(Integer.valueOf(conversationId)) < time) {
                                mapLastModifiedGroupInfo.put(Integer.valueOf(conversationId), time);
                                isLastModified = true;
                            }
                            int joinUserId = obMessage.getInt("from");
                            AzContact joinUser = UserManager.getInstance().getContactUserId(joinUserId);
                            if (joinUser == null) {
                                WaitForUserInfoPacket.put(joinUserId, packet);
                                addToMapPacketMessage(packet, chatType + "_" + conversationId, packetMessageId);
                                return;
                            }

                            int groupId = obMessage.getInt("group");
                            Group group = Common.userDb.getGroupByGroupId(groupId);
                            if (isLastModified) {
                                try {
                                    JSONArray arrayMember = new JSONArray(group.getStringUsers());
                                    arrayMember.put(joinUserId);
                                    group.setStringUsers(arrayMember.toString());
                                    Common.userDb.updateGroup(group);
                                    isChangeInfo = true;
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }

                            //tao text
                            text = Common.context.getString(R.string.chatsdk_join_to_group, joinUser.getName());
                        } else if (notifyServiceType == ServiceType.MAKE_CHAT_GROUP_NOTIFICATION.getValue()) {//make chat group
//                            MAKE_CHAT_GROUP_NOTIFICATION | DATA={"time":1450769018,"created":1450769018089,"admin":35668,"name":"Aaaa","adminFullname":"phunv","msgId":0,"group":93,"members":[31854,31218,31852,34431,35668]}
                            int adminId = obMessage.getInt(Constant.ChatGroup.Data.GROUP_ADMIN);
                            JSONArray jsonMembers = obMessage.getJSONArray("members");
                            // check thang adminId co khong
                            AzContact adminUser = UserManager.getInstance().getContactUserId(adminId);
                            if (adminUser == null) {
                                WaitForUserInfoPacket.put(adminId, packet);
                                addToMapPacketMessage(packet, chatType + "_" + conversationId, packetMessageId);
                                return;
                            }
                            List<AzContact> members = new ArrayList<>();
                            for (int ii = 0; ii < jsonMembers.length(); ii++) {
                                int memberId = jsonMembers.getInt(ii);
                                AzContact member = UserManager.getInstance().getContactUserId(memberId);
                                if (member == null) {
                                    WaitForUserInfoPacket.put(memberId, packet);
                                    addToMapPacketMessage(packet, chatType + "_" + conversationId, packetMessageId);
                                    return;
                                } else
                                    members.add(member);
                            }
                            AzContact admin = UserManager.getInstance().getContactUserId(adminId);
                            if (admin == null) {
                                admin = UserManager.getInstance().getContactUserId(adminId);
                            }
                            if (admin != null) {
                                if (admin.getName() != null && admin.getName().length() > 0)
                                    text = admin.getName();
                            }
                            int groupId = obMessage.getInt("group");
                            Group group = Common.userDb.getGroupByGroupId(groupId);
                            if (group != null && group.getPublicChat() == 1) {
                                text = text + " " + Common.context.getString(R.string.chatsdk_created_the_channel);
                            }else {
                                text = text + " " + Common.context.getString(R.string.chatsdk_created_the_group);
                            }

                            if (group != null) {
                                text = text + " " + group.getGroupName();
                            }
                        } else if (notifyServiceType == ServiceType.INVITE_CHAT_GROUP_NOTIFICATION.getValue()) {//invite chat group
//                            INVITE_CHAT_GROUP_NOTIFICATION | DATA={"groupAvatar":"","time":1450770041,"created":1450770041048,"admin":35668,"name":"bbn","msgId":56186484,"from":35668,"group":76,"invited":[31854],"members":[31854,31218,35649,34431,35668]}
                            long time = obMessage.optLong("time");
                            boolean isLastModified = false;
                            if (mapLastModifiedGroupInfo.containsKey(Integer.valueOf(conversationId)) && mapLastModifiedGroupInfo.get(Integer.valueOf(conversationId)) < time) {
                                mapLastModifiedGroupInfo.put(Integer.valueOf(conversationId), time);
                                isLastModified = true;
                            }
                            int adminId = obMessage.getInt(Constant.ChatGroup.Data.GROUP_ADMIN);
                            int from = obMessage.getInt("from");
                            JSONArray jsonInvited = obMessage.getJSONArray("invited");
                            JSONArray jsonMembers = obMessage.getJSONArray("members");
                            // check thang adminId co khong
                            AzContact adminUser = UserManager.getInstance().getContactUserId(adminId);
                            if (adminUser == null) {
                                WaitForUserInfoPacket.put(adminId, packet);
                                addToMapPacketMessage(packet, chatType + "_" + conversationId, packetMessageId);
                                return;
                            }
                            AzContact fromUser = UserManager.getInstance().getContactUserId(from);
                            if (fromUser == null) {
                                WaitForUserInfoPacket.put(from, packet);
                                addToMapPacketMessage(packet, chatType + "_" + conversationId, packetMessageId);
                                return;
                            }
                            List<AzContact> inviteds = new ArrayList<>();
                            for (int ii = 0; ii < jsonInvited.length(); ii++) {
                                int invitedId = jsonInvited.getInt(ii);
                                AzContact invitedMember = UserManager.getInstance().getContactUserId(invitedId);
                                if (invitedMember == null) {
                                    WaitForUserInfoPacket.put(invitedId, packet);
                                    addToMapPacketMessage(packet, chatType + "_" + conversationId, packetMessageId);
                                    return;
                                } else
                                    inviteds.add(invitedMember);
                            }
                            List<AzContact> members = new ArrayList<>();
                            for (int ii = 0; ii < jsonMembers.length(); ii++) {
                                int memberId = jsonMembers.getInt(ii);
                                AzContact member = UserManager.getInstance().getContactUserId(memberId);
                                if (member == null) {
                                    WaitForUserInfoPacket.put(memberId, packet);
                                    addToMapPacketMessage(packet, chatType + "_" + conversationId, packetMessageId);
                                    return;
                                } else {
                                    members.add(member);
                                }
                            }

                            text = fromUser.getName() + " " + Common.context.getString(R.string.chatsdk_invited_the_group);

                            for (AzContact member : inviteds) {
                                text = text + " " + member.getName();
                                if (i < inviteds.size() - 1) {
                                    text = text + ",";
                                }
                            }
                            if (text.charAt(text.length() - 1) == ',') {
                                text = text.substring(0, text.length() - 1);
                            }

                            int groupId = obMessage.getInt("group");
                            Group group = Common.userDb.getGroupByGroupId(groupId);
                            if (isLastModified) {
                                group.generationStringUser(members);
                                group.setCount(members.size());
                                Common.userDb.updateGroup(group);
                                isChangeInfo = true;
                            }

                            if (group != null && group.getPublicChat() == 1) {
                                text = text + " " + Common.context.getString(R.string.chatsdk_to_channel);
                            } else {
                                text = text + " " + Common.context.getString(R.string.chatsdk_to_group);
                            }
                        } else if (notifyServiceType == ServiceType.LEAVE_CHAT_GROUP_NOTIFICATION.getValue()) {//make chat group
//                            LEAVE_CHAT_GROUP_NOTIFICATION | DATA={"groupAvatar":"","created":1450770695584,"admin":35668,"name":"kakakakakakakakakaka","msgId":56187198,"from":35668,"leaveUser":31218,"group":76,"members":[31854,35649,34431,35668]}
                            long time = obMessage.optLong("created");
                            boolean isLastModified = false;
                            if (mapLastModifiedGroupInfo.containsKey(Integer.valueOf(conversationId)) && mapLastModifiedGroupInfo.get(Integer.valueOf(conversationId)) < time) {
                                mapLastModifiedGroupInfo.put(Integer.valueOf(conversationId), time);
                                isLastModified = true;
                            }
                            int adminId = obMessage.getInt(Constant.ChatGroup.Data.GROUP_ADMIN);
                            int leaveUserId = obMessage.getInt("leaveUser");
                            int from = obMessage.getInt("from");
                            AzContact fromMember = UserManager.getInstance().getContactUserId(from);
                            if (fromMember == null) {
                                WaitForUserInfoPacket.put(from, packet);
                                addToMapPacketMessage(packet, chatType + "_" + conversationId, packetMessageId);
                                return;
                            }
                            AzContact leaveUser = UserManager.getInstance().getContactUserId(leaveUserId);
                            if (leaveUser == null) {
                                WaitForUserInfoPacket.put(leaveUserId, packet);
                                addToMapPacketMessage(packet, chatType + "_" + conversationId, packetMessageId);
                                return;
                            }
                            int groupId = obMessage.getInt("group");
                            Group group = Common.userDb.getGroupByGroupId(groupId);
                            List<AzContact> users = group.getUsers();
                            for (AzContact user : users) {
                                if (leaveUserId == user.getUserId() && isLastModified) {
                                    users.remove(user);
                                    group.generationStringUser(users);
                                    group.setCount(users.size() - 1);
                                    if (leaveUserId == Common.userId) {
                                        group.setMemberOfGroup(Group.IS_LEAVE);
                                    }
                                    if (adminId > 0) {
                                        group.setAdminId(adminId);
                                    }
                                    Common.userDb.updateGroup(group);
                                    isChangeInfo = true;
                                    break;
                                }
                            }

                            if (leaveUserId == from) {//nguoi khac roi nhom
                                if (group != null && group.getPublicChat() == 1) {
                                    text = fromMember.getName() + " " + Common.context.getString(R.string.chatsdk_leave_from_channel);
                                } else {
                                    text = fromMember.getName() + " " + Common.context.getString(R.string.chatsdk_leave_from_group);
                                }
                            } else {
                                text = fromMember.getName() + " " + Common.context.getString(R.string.chatsdk_kick_member) + " "
                                        + leaveUser.getName();
                            }
                        } else if (notifyServiceType == ServiceType.CHAT_GROUP_RENAME_NOTIFICATION.getValue()) {//make chat group
//                            CHAT_GROUP_RENAME_NOTIFICATION | DATA={"groupAvatar":"","created":1450770659936,"name":"kakakakakakakakakaka","msgId":56187197,"from":35668,"group":76}
                            boolean isLastModified = false;
                            if (mapLastModifiedGroupInfo.containsKey(Integer.valueOf(conversationId)) && mapLastModifiedGroupInfo.get(Integer.valueOf(conversationId)) < created) {
                                mapLastModifiedGroupInfo.put(Integer.valueOf(conversationId), created);
                                isLastModified = true;
                            }
                            int from = obMessage.getInt("from");
                            String newNameGroup = obMessage.getString("name");
                            AzContact fromUser = UserManager.getInstance().getContactUserId(from);
                            if (fromUser == null) {
                                WaitForUserInfoPacket.put(from, packet);
                                addToMapPacketMessage(packet, chatType + "_" + conversationId, packetMessageId);
                                return;
                            }
                            int groupId = obMessage.getInt("group");
                            Group group = Common.userDb.getGroupByGroupId(groupId);
                            if (isLastModified && group.getGroupName() != newNameGroup) {
                                group.setGroupName(newNameGroup);
                                Common.userDb.updateGroup(group);
                                isChangeInfo = true;
                            }
                            if (group != null && group.getPublicChat() == 1) {
                                text = fromUser.getName() + " " + Common.context.getString(R.string.chatsdk_rename_channel_to) + " "
                                        + newNameGroup;
                            } else {
                                text = fromUser.getName() + " " + Common.context.getString(R.string.chatsdk_rename_group_to) + " "
                                        + newNameGroup;
                            }
                        }
                    }
                    break;
                }

                Date date = new Date(created);
                String dateTime = DateTimeUtils.getStringTime(date);
                IMMessage message1 = Common.messageDb.getMessageByMsgId(msgId);
                if (message1 != null) {
                    if (deleted == 1) {//delete
                        Common.messageDb.deleteMessageById(msgId);
                    } else {
                        message1.setFullname(name);
                        message1.setState(state);
                        message1.setDatetime(dateTime);
                        message1.setShortDate(DateTimeUtils.getTime(date));
                        message1.setType(serviceType);
                        message1.setChatType(chatType);
                        if (chatType == Constant.CHAT_TYPE_PRIVATE) {
                            message1.setFromUserId(senderId);
                            message1.setToUserId(receiverId);
                        } else if (chatType == Constant.CHAT_TYPE_GROUP) {
                            if (senderId != Common.userId) {
                                message1.setToUserId(Common.userId);
                                message1.setFromUserId(receiverId);
                            } else {
                                message1.setToUserId(receiverId);
                                message1.setFromUserId(Common.userId);
                            }
                        } else if (chatType == Constant.CHAT_TYPE_BROADCAST) {
                            message1.setFromUserId(Common.userId);
                            message1.setToUserId(conversationId);
                        }
                        if (senderId == Common.userId)
                            message1.setIsRead(Constant.MESSAGE_READ);
                        else
                            message1.setIsRead(state);
                        message1.setFileSize(fileLength);
                        message1.setText(text);
                        message1.setDuration(duration);
                        if (fileName.length() > 0)
                            message1.setText(fileName);
                        if (duration > 0) {
                            message1.setText(Utils.getCallTime((long) duration * 1000));
                        }
//                        if(thumbVideo.length() > 0){
//                            message1.setThumbnailUrl(thumbVideo);
//                        }
//                        if (message1.getThumbnail() == null || message1.getThumbnail().length() == 0)
//                            message1.setThumbnail(thumbVideo);
                        message1.setFileUrl(url);
                        message1.setStickerName(imgName);
                        message1.setStickerCategory(catId);
                        message1.setConversationId(conversationId);
                        message1.setAddress(text);
                        message1.setLatitude(latOrWidth);
                        message1.setLongitude(lngOrHeight);
                        message1.setSenderId(fromId);
                        if (message1.getPath() == null || message1.getPath().length() == 0)
                            message1.setPath(url);
                        message1.setCreated(created);
                        message1.setBroadcastId(broadcastId);
                        Common.messageDb.updateMessage(message1);
                        messages.add(message1);

                        if (readUnread == Constant.MESSAGE_UNREAD) {
                            Common.mSendPacketBusiness.responseMessageGroup(message1);
                        }
                        if (message1.getIsRead() == Constant.MESSAGE_UNREAD) {
                            unReadMessages.add(message1);
                            if (maxCreated < created)
                                maxCreated = created;
                            if (!mapLastMsgUnread.containsKey(Integer.valueOf(conversationId)))
                                mapLastMsgUnread.put(Integer.valueOf(conversationId), 0L);
                            long currentMinCreatedUnread = mapLastMsgUnread.get(Integer.valueOf(conversationId));
                            if (currentMinCreatedUnread == 0 || currentMinCreatedUnread > created) {
                                currentMinCreatedUnread = created;
                                mapLastMsgUnread.put(Integer.valueOf(conversationId), currentMinCreatedUnread);
                            }
                        }
                    }
                } else {
                    if (deleted == 0) {
                        IMMessage message = new IMMessage(senderId, receiverId, text, dateTime, serviceType, chatType);
                        message.setMsgId(msgId);
                        message.setFullname(name);
                        if (senderId == Common.userId) {
                            message.setIsRead(Constant.MESSAGE_READ);
                        } else {
                            message.setIsRead(state);
                        }
                        message.setState(state);
                        message.setShortDate(DateTimeUtils.getTime(date));
                        if (chatType == Constant.CHAT_TYPE_PRIVATE) {
                            message.setFromUserId(senderId);
                            message.setToUserId(receiverId);
                        } else if (chatType == Constant.CHAT_TYPE_GROUP) {
                            if (senderId != Common.userId) {
                                message.setToUserId(Common.userId);
                                message.setFromUserId(receiverId);
                            } else {
                                message.setToUserId(receiverId);
                                message.setFromUserId(Common.userId);
                            }
                        } else if (chatType == Constant.CHAT_TYPE_BROADCAST) {
                            message.setFromUserId(Common.userId);
                            message.setToUserId(conversationId);
                        }
                        message.setFileSize(fileLength);
                        message.setText(text);
                        if (fileName.length() > 0)
                            message.setText(fileName);
                        message.setDuration(duration);
                        if (duration > 0) {
                            message.setText(Utils.getCallTime((long) duration * 1000));
                        }
//                        if(thumbVideo.length() > 0){
//                            message.setThumbnailUrl(thumbVideo);
//                        }
//                        if (message.getThumbnail() == null || message.getThumbnail().length() == 0)
//                            message.setThumbnail(thumbVideo);
                        message.setFileUrl(url);
                        message.setStickerName(imgName);
                        message.setStickerCategory(catId);
                        message.setConversationId(conversationId);
                        message.setAddress(text);
                        message.setLatitude(latOrWidth);
                        message.setLongitude(lngOrHeight);
                        message.setSenderId(fromId);
                        message.setPath(url);
                        message.setCreated(created);
                        message.setBroadcastId(broadcastId);
                        insertMessages.add(message);
                        messages.add(message);

                        if (readUnread == Constant.MESSAGE_UNREAD) {
                            Common.mSendPacketBusiness.responseMessageGroup(message);
                        }
                        if (message.getIsRead() == Constant.MESSAGE_UNREAD) {
                            unReadMessages.add(message);
                            if (maxCreated < created)
                                maxCreated = created;
                            if (!mapLastMsgUnread.containsKey(Integer.valueOf(conversationId)))
                                mapLastMsgUnread.put(Integer.valueOf(conversationId), 0L);
                            long currentMinCreatedUnread = mapLastMsgUnread.get(Integer.valueOf(conversationId));
                            if (currentMinCreatedUnread == 0 || currentMinCreatedUnread > created) {
                                currentMinCreatedUnread = created;
                                Utils.log("+++++++++++++++++++lastMsgUnread=" + currentMinCreatedUnread);
                                mapLastMsgUnread.put(Integer.valueOf(conversationId), currentMinCreatedUnread);
                            }
                        }
                    }
                }

                if (i == arrayListMessage.length() - 1) {
                    lastMsgUnreadCreated = created;
                }
            }

            //insert and update message
            if (insertMessages.size() > 0) {
                Common.messageDb.insertMessages(insertMessages);
            }

            if (readUnread == Constant.MESSAGE_UNREAD && messages.size() > 0) {
                //send ban tin dilivery
                SendPacketBusiness.deliveredMessage(messages, conversationId, lastMsgUnreadCreated, chatType);
            }
            Conversation conversation = Common.messageDb.getConversationByUserId(conversationId, chatType);
            if (conversation != null && conversation.getModifiedMsg() < maxModifiedMsg) {
                conversation.setModifiedMsg(maxModifiedMsg);
                Common.messageDb.updateConversationModifiedMsg(conversation);
            }

            //get list unread
            if (page == 1 && readUnread == Constant.MESSAGE_READ) {
                SendPacketBusiness.getListMessageUnread(conversationId, chatType);
            }

            Map<Integer, Packet> mapPacket = mapPacketMessage.get(chatType + "_" + conversationId);
            if (mapPacket != null && packetMessageId > 0) {
                mapPacket.remove(Integer.valueOf(packetMessageId));
            }

            //cho api registerSyncMessage
            if (AzStackClient.getInstance().getAzStackSyncMessageListener() != null && conversation != null) {
                List<AzStackMessage> azStackMessages = new ArrayList<>();
                for (IMMessage imMessage : messages) {
                    azStackMessages.add(Utils.gen(imMessage));
                }
                AzStackClient.getInstance().getAzStackSyncMessageListener().onUpdateMessages(conversation.getId(), azStackMessages);
            }

            int updateLastPage = 0;
            if (done == 1 && readUnread == Constant.MESSAGE_UNREAD) {
                if (mapPacket == null || mapPacket.size() == 0) {//khong con tin nao thi send
                    if (AzStackClient.getInstance().getAzStackSyncMessageListener() != null && conversation != null) {
                        AzStackClient.getInstance().getAzStackSyncMessageListener().onSyncMessagesComplete(conversation.getId());
                    }
                    updateLastPage = 1;
                }
            } else {
                int waitForInfo = packet.optFieldInt("waitForInfo", 0);
                if (waitForInfo == 1 && (mapPacket == null || mapPacket.size() == 0)) {
                    if (AzStackClient.getInstance().getAzStackSyncMessageListener() != null && conversation != null) {
                        AzStackClient.getInstance().getAzStackSyncMessageListener().onSyncMessagesComplete(conversation.getId());
                    }
                    updateLastPage = 1;
                }
            }

            if (conversation != null) {
                if (!mapLastMsgUnread.containsKey(Integer.valueOf(conversationId)))
                    mapLastMsgUnread.put(Integer.valueOf(conversationId), 0L);
                long currentMinCreatedUnread = mapLastMsgUnread.get(Integer.valueOf(conversationId));
                conversation.setLastMsgUnread(currentMinCreatedUnread);
                Common.messageDb.updateConversation(conversation);
                //add them 1 page vao
                NotifyService.notifyUpdateOnePageMessage(conversation.getId(), messages, unReadMessages, maxCreated, updateLastPage, page, readUnread);
                if (isChangeInfo && (conversation.getChatType() == Constant.CHAT_TYPE_GROUP
                        || conversation.getChatType() == Constant.CHAT_TYPE_BROADCAST
                        || conversation.getChatType() == Constant.CHAT_TYPE_ROOM)) {
                    GroupNotifyService.notifyGroupInfo(conversationId);
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
