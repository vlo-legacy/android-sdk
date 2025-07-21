package com.chatsdk.network.worker;

import android.util.Log;

import com.chatsdk.AzStackClient;
import com.chatsdk.R;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DateTimeUtils;
import com.chatsdk.common.PrefUtils;
import com.chatsdk.common.Utils;
import com.chatsdk.common.WaitForUserInfoPacket;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Group;
import com.chatsdk.database.model.IMFile;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;
import com.chatsdk.network.worker.group.MakeChatGroupNotification;
import com.chatsdk.service.NotifyService;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Created by luannguyen on 11/8/2016.
 */

public class ListFilesByPage extends ProcessorBase {

    public static List<String> lstFiles = new ArrayList<>();
    public static long minTime;

    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            int done = packet.getFieldInt("done");
            JSONArray arrayListMessage = (JSONArray) packet.getField("list");
            ArrayList<IMFile> messages = new ArrayList<>();
            List<IMFile> insertMessages = new ArrayList<>();
            for (int i = 0; i < arrayListMessage.length(); i++) {
                JSONObject obMessage = arrayListMessage.getJSONObject(i);
                long created = obMessage.getLong("created");
                int receiverId = obMessage.getInt("receiverId");
                int msgId = obMessage.getInt("msgId");
                int senderId = obMessage.getInt("senderId");
                int fromId = obMessage.optInt("from");
                int type = obMessage.optInt("type", 0);
                int chatType = obMessage.getInt("chatType");
                int serviceType = obMessage.getInt("serviceType");
                int state = obMessage.getInt("status");
                if (state == 6) {
                    state = Constant.MESSAGE_DELETED;
                    if (senderId == Common.userId) {
                        serviceType = Constant.TYPE_MESSAGE_SENT;
                    } else {
                        serviceType = Constant.TYPE_MESSAGE_INCOME;
                    }
                } else {
                    chatType = ListConversation.getChatType(chatType);
                    state = ListConversation.getState(state, senderId);
                    serviceType = ListConversation.getServiceType(serviceType, senderId, chatType, type);
                }
                int deleted = obMessage.getInt("deleted");
//                long modified = obMessage.optLong("modified");
                int conversationId = obMessage.optInt("group");
                if (conversationId == 0) {
                    conversationId = (receiverId == Common.userId ? senderId : receiverId);
                }
                if (created < minTime || minTime == 0) {
                    minTime = created;
                }
                double duration = 0;
                String text = "";
                int fileLength = 0;//file
                String fileName = "";//file
                String url = "";//file//sticker
                String imgName = "";//sticker
                int catId = 0;//sticker
                String latOrWidth = "", lngOrHeight = "";
                String thumbVideo = "";

                String name = "";
                //check xem thang receiverId vs senderId da co chua
                Log.i("TESST", "++++++++++Test File = " + obMessage.toString());
                if (chatType == Constant.CHAT_TYPE_GROUP) {//receiverid luon la group
                    //chattype group thi thang receiver luon la group
                    Packet packetQueueG = new Packet(packet);
                    JSONArray arrayListConversationQueueG = new JSONArray();
                    arrayListConversationQueueG.put(obMessage);
                    packetQueueG.setField("list", arrayListConversationQueueG);
                    if (!MakeChatGroupNotification.checkAndGetGroupInfo(receiverId, packetQueueG)) {
                        lstFiles.add(senderId + "_" + msgId + "_" + serviceType);
                        if (i == arrayListMessage.length() - 1) {
                            WaitForUserInfoPacket.putConversationPacket();
                        }
                        continue;
                    }
                    //check thang senderId
                    if (senderId != Common.userId) {
                        AzContact contact = UserManager.getInstance().getContactUserId(senderId);
                        if (contact == null) {
                            Packet packetQueue = new Packet(packet);
                            JSONArray arrayListConversationQueue = new JSONArray();
                            arrayListConversationQueue.put(obMessage);
                            packetQueue.setField("list", arrayListConversationQueue);
                            WaitForUserInfoPacket.addConversationPacket(senderId, packetQueue);
                            lstFiles.add(senderId + "_" + msgId + "_" + serviceType);
                            if (i == arrayListMessage.length() - 1) {
                                WaitForUserInfoPacket.putConversationPacket();
                            }
                            continue;
                        }
                    }
                } else if (chatType == Constant.CHAT_TYPE_PRIVATE) {
                    int checkId = senderId == Common.userId ? receiverId : senderId;
                    AzContact contact = UserManager.getInstance().getContactUserId(checkId);
                    if (contact == null) {
//                        Packet packetQueue = new Packet(packet);
//                        JSONArray arrayListConversationQueue = new JSONArray();
//                        arrayListConversationQueue.put(obMessage);
//                        packetQueue.setField("list", arrayListConversationQueue);
//                        packetQueue.setField("done", 1);
//                        WaitForUserInfoPacket.put(checkId, packetQueue);
                        Packet packetQueue = new Packet(packet);
                        JSONArray arrayListConversationQueue = new JSONArray();
                        arrayListConversationQueue.put(obMessage);
                        packetQueue.setField("list", arrayListConversationQueue);
                        WaitForUserInfoPacket.addConversationPacket(checkId, packetQueue);
                        lstFiles.add(senderId + "_" + msgId + "_" + serviceType);
                        if (i == arrayListMessage.length() - 1) {
                            WaitForUserInfoPacket.putConversationPacket();
                        }
                        continue;
                    }
                    name = contact.getName();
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
//                    case Constant.TYPE_VIDEO_SEND:
//                    case Constant.TYPE_VIDEO_INCOME:{
//                        url = obMessage.optString("url");
//                        fileLength = obMessage.optInt("fileLength");
//                        fileName = obMessage.optString("fileName");
//                        thumbVideo = obMessage.optString("thumbnailUrl");
//                        Log.e("listFile", thumbVideo+"");
//                    }
//                    break;
                    case Constant.TYPE_FILE_SENT:
                    case Constant.TYPE_FILE_INCOME: {
                        url = obMessage.optString("url");
                        fileLength = obMessage.optInt("fileLength");
                        fileName = obMessage.optString("fileName");
                    }
                    break;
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
                        if (notifyServiceType == ServiceType.MAKE_CHAT_GROUP_NOTIFICATION.getValue()) {//make chat group
//                            MAKE_CHAT_GROUP_NOTIFICATION | DATA={"time":1450769018,"created":1450769018089,"admin":35668,"name":"Aaaa","adminFullname":"phunv","msgId":0,"group":93,"members":[31854,31218,31852,34431,35668]}
                            int adminId = obMessage.getInt(Constant.ChatGroup.Data.GROUP_ADMIN);
                            JSONArray jsonMembers = obMessage.getJSONArray("members");
                            // check thang adminId co khong
                            AzContact adminUser = UserManager.getInstance().getContactUserId(adminId);
                            if (adminUser == null) {
                                Packet packetQueue = new Packet(packet);
                                JSONArray arrayListConversationQueue = new JSONArray();
                                arrayListConversationQueue.put(obMessage);
                                packetQueue.setField("list", arrayListConversationQueue);
                                WaitForUserInfoPacket.addConversationPacket(adminId, packetQueue);
                                lstFiles.add(senderId + "_" + msgId + "_" + serviceType);
                                if (i == arrayListMessage.length() - 1) {
                                    WaitForUserInfoPacket.putConversationPacket();
                                }
                                continue;
                            }
                            List<AzContact> members = new ArrayList<>();
                            for (int ii = 0; ii < jsonMembers.length(); ii++) {
                                int memberId = jsonMembers.getInt(ii);
                                AzContact member = UserManager.getInstance().getContactUserId(memberId);
                                if (member == null) {
                                    Packet packetQueue = new Packet(packet);
                                    JSONArray arrayListConversationQueue = new JSONArray();
                                    arrayListConversationQueue.put(obMessage);
                                    packetQueue.setField("list", arrayListConversationQueue);
                                    WaitForUserInfoPacket.addConversationPacket(memberId, packetQueue);
                                    lstFiles.add(senderId + "_" + msgId + "_" + serviceType);
                                    if (i == arrayListMessage.length() - 1) {
                                        WaitForUserInfoPacket.putConversationPacket();
                                    }
                                    continue;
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
                            text = text + " " + Common.context.getString(R.string.chatsdk_created_the_group);
                            int groupId = obMessage.getInt("group");
                            Group group = Common.userDb.getGroupByGroupId(groupId);
                            if (group != null) {
                                text = text + " " + group.getGroupName();
                            }
                        } else if (notifyServiceType == ServiceType.INVITE_CHAT_GROUP_NOTIFICATION.getValue()) {//make chat group
//                            INVITE_CHAT_GROUP_NOTIFICATION | DATA={"groupAvatar":"","time":1450770041,"created":1450770041048,"admin":35668,"name":"bbn","msgId":56186484,"from":35668,"group":76,"invited":[31854],"members":[31854,31218,35649,34431,35668]}
                            int adminId = obMessage.getInt(Constant.ChatGroup.Data.GROUP_ADMIN);
                            int from = obMessage.getInt("from");
                            JSONArray jsonMembers = obMessage.getJSONArray("invited");
                            // check thang adminId co khong
                            AzContact adminUser = UserManager.getInstance().getContactUserId(adminId);
                            if (adminUser == null) {
                                Packet packetQueue = new Packet(packet);
                                JSONArray arrayListConversationQueue = new JSONArray();
                                arrayListConversationQueue.put(obMessage);
                                packetQueue.setField("list", arrayListConversationQueue);
                                WaitForUserInfoPacket.addConversationPacket(adminId, packetQueue);
                                lstFiles.add(senderId + "_" + msgId + "_" + serviceType);
                                if (i == arrayListMessage.length() - 1) {
                                    WaitForUserInfoPacket.putConversationPacket();
                                }
                                continue;
                            }
                            AzContact fromUser = UserManager.getInstance().getContactUserId(from);
                            if (fromUser == null) {
                                Packet packetQueue = new Packet(packet);
                                JSONArray arrayListConversationQueue = new JSONArray();
                                arrayListConversationQueue.put(obMessage);
                                packetQueue.setField("list", arrayListConversationQueue);
                                WaitForUserInfoPacket.addConversationPacket(from, packetQueue);
                                lstFiles.add(senderId + "_" + msgId + "_" + serviceType);
                                if (i == arrayListMessage.length() - 1) {
                                    WaitForUserInfoPacket.putConversationPacket();
                                }
                                continue;
                            }
                            List<AzContact> members = new ArrayList<>();
                            for (int ii = 0; ii < jsonMembers.length(); ii++) {
                                int memberId = jsonMembers.getInt(ii);
                                AzContact member = UserManager.getInstance().getContactUserId(memberId);
                                if (member == null) {
                                    Packet packetQueue = new Packet(packet);
                                    JSONArray arrayListConversationQueue = new JSONArray();
                                    arrayListConversationQueue.put(obMessage);
                                    packetQueue.setField("list", arrayListConversationQueue);
                                    WaitForUserInfoPacket.addConversationPacket(memberId, packetQueue);
                                    lstFiles.add(senderId + "_" + msgId + "_" + serviceType);
                                    if (i == arrayListMessage.length() - 1) {
                                        WaitForUserInfoPacket.putConversationPacket();
                                    }
                                    continue;
                                } else
                                    members.add(member);
                            }
                            text = fromUser.getName() + " " + Common.context.getString(R.string.chatsdk_invited_the_group);

                            for (AzContact member : members) {
                                text = text + " " + member.getName();
                                if (i < members.size() - 1) {
                                    text = text + ",";
                                }
                            }
                            if (text.charAt(text.length() - 1) == ',') {
                                text = text.substring(0, text.length() - 1);
                            }
                            text = text + " " + Common.context.getString(R.string.chatsdk_to_group);
                        } else if (notifyServiceType == ServiceType.LEAVE_CHAT_GROUP_NOTIFICATION.getValue()) {//make chat group
//                            LEAVE_CHAT_GROUP_NOTIFICATION | DATA={"groupAvatar":"","created":1450770695584,"admin":35668,"name":"kakakakakakakakakaka","msgId":56187198,"from":35668,"leaveUser":31218,"group":76,"members":[31854,35649,34431,35668]}
                            int adminId = obMessage.getInt(Constant.ChatGroup.Data.GROUP_ADMIN);
                            int leaveUserId = obMessage.getInt("leaveUser");
                            int from = obMessage.getInt("from");
                            AzContact fromMember = UserManager.getInstance().getContactUserId(from);
                            if (fromMember == null) {
                                Packet packetQueue = new Packet(packet);
                                JSONArray arrayListConversationQueue = new JSONArray();
                                arrayListConversationQueue.put(obMessage);
                                packetQueue.setField("list", arrayListConversationQueue);
                                WaitForUserInfoPacket.addConversationPacket(from, packetQueue);
                                lstFiles.add(senderId + "_" + msgId + "_" + serviceType);
                                if (i == arrayListMessage.length() - 1) {
                                    WaitForUserInfoPacket.putConversationPacket();
                                }
                                continue;
                            }
                            AzContact leaveUser = UserManager.getInstance().getContactUserId(leaveUserId);
                            if (leaveUser == null) {
                                Packet packetQueue = new Packet(packet);
                                JSONArray arrayListConversationQueue = new JSONArray();
                                arrayListConversationQueue.put(obMessage);
                                packetQueue.setField("list", arrayListConversationQueue);
                                WaitForUserInfoPacket.addConversationPacket(leaveUserId, packetQueue);
                                lstFiles.add(senderId + "_" + msgId + "_" + serviceType);
                                if (i == arrayListMessage.length() - 1) {
                                    WaitForUserInfoPacket.putConversationPacket();
                                }
                                continue;
                            }
                            if (leaveUserId == from) {//nguoi khac roi nhom
                                text = fromMember.getName() + " " + Common.context.getString(R.string.chatsdk_leave_from_group);
                            } else {
                                text = fromMember.getName() + " " + Common.context.getString(R.string.chatsdk_kick_member) + " "
                                        + leaveUser.getName();
                            }
                        } else if (notifyServiceType == ServiceType.CHAT_GROUP_RENAME_NOTIFICATION.getValue()) {//make chat group
//                            CHAT_GROUP_RENAME_NOTIFICATION | DATA={"groupAvatar":"","created":1450770659936,"name":"kakakakakakakakakaka","msgId":56187197,"from":35668,"group":76}
                            int from = obMessage.getInt("from");
                            String newNameGroup = obMessage.getString("name");
                            AzContact fromUser = UserManager.getInstance().getContactUserId(from);
                            if (fromUser == null) {
                                Packet packetQueue = new Packet(packet);
                                JSONArray arrayListConversationQueue = new JSONArray();
                                arrayListConversationQueue.put(obMessage);
                                packetQueue.setField("list", arrayListConversationQueue);
                                WaitForUserInfoPacket.addConversationPacket(from, packetQueue);
                                lstFiles.add(senderId + "_" + msgId + "_" + serviceType);
                                if (i == arrayListMessage.length() - 1) {
                                    WaitForUserInfoPacket.putConversationPacket();
                                }
                                continue;
                            }
                            text = fromUser.getName() + " " + Common.context.getString(R.string.chatsdk_rename_group_to) + " "
                                    + newNameGroup;
                        }
                    }
                    break;
                }

                Date date = new Date(created);
                String dateTime = DateTimeUtils.getStringTime(date);
                IMFile message1 = Common.messageDb.getMessageByFileId(msgId);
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
                        } else {
                            if (senderId != Common.userId) {
                                message1.setToUserId(Common.userId);
                                message1.setFromUserId(receiverId);
                            } else {
                                message1.setToUserId(receiverId);
                                message1.setFromUserId(Common.userId);
                            }
                        }
                        if (senderId == Common.userId)
                            message1.setIsRead(Constant.MESSAGE_READ);
                        else if (message1.getState() != Constant.MESSAGE_READ)
                            message1.setIsRead(state);
                        else message1.setIsRead(Constant.MESSAGE_READ);
                        message1.setFileSize(fileLength);
                        message1.setText(text);
                        message1.setDuration(duration);
                        if (fileName.length() > 0)
                            message1.setText(fileName);
                        if (duration > 0) {
                            message1.setText(Utils.getCallTime((long) duration * 1000));
                        }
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
                        Common.messageDb.updateFile(message1);
                        lstFiles.remove(senderId + "_" + msgId + "_" + serviceType);
                        messages.add(message1);
                    }
                } else {
                    if (deleted == 0) {
                        IMFile message = new IMFile(senderId, receiverId, text, dateTime, serviceType, chatType);
                        message.setMsgId(msgId);
                        message.setFullname(name);
                        if (senderId == Common.userId)
                            message.setIsRead(Constant.MESSAGE_READ);
                        else
                            message.setIsRead(state);
                        message.setState(state);
                        message.setShortDate(DateTimeUtils.getTime(date));
                        if (chatType == Constant.CHAT_TYPE_PRIVATE) {
                            message.setFromUserId(senderId);
                            message.setToUserId(receiverId);
                        } else {
                            if (senderId != Common.userId) {
                                message.setToUserId(Common.userId);
                                message.setFromUserId(receiverId);
                            } else {
                                message.setToUserId(receiverId);
                                message.setFromUserId(Common.userId);
                            }
                        }
                        message.setFileSize(fileLength);
                        message.setText(text);
                        if (fileName.length() > 0)
                            message.setText(fileName);
                        message.setDuration(duration);
                        if (duration > 0) {
                            message.setText(Utils.getCallTime((long) duration * 1000));
                        }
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
                        insertMessages.add(message);
                        lstFiles.remove(senderId + "_" + msgId + "_" + serviceType);
                        messages.add(message);
                    }
                }
            }

            //insert and update message
            if (insertMessages.size() > 0) {
                Common.messageDb.insertFiles(insertMessages);
            }

            long lastUpdateFile = PrefUtils.getLong(Constant.PREF_OLDEST_LOADED_FILE, 0);
            if (minTime < lastUpdateFile || lastUpdateFile == 0) {
                PrefUtils.putLong(Constant.PREF_OLDEST_LOADED_FILE, minTime);
            }

            NotifyService.notifyGetFileByPage(messages, done);
            if (lstFiles.size() == 0) {
                long minTimeFromDb = PrefUtils.getLong(Constant.PREF_NEWEST_LOADED_FILE, 0); // get newest time from db
                if (minTime > minTimeFromDb && minTimeFromDb > 0) {
                    AzStackClient.getInstance().getFilesByPage(minTime);
                } else {
                    PrefUtils.putLong(Constant.PREF_NEWEST_LOADED_FILE, Common.messageDb.getNewestFileTimeFromDb());
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
