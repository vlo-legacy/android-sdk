package com.chatsdk.network.worker.group;

import android.util.Log;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.R;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.WaitForUserInfoPacket;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Group;
import com.chatsdk.network.connect.ConnectionManager;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;
import com.chatsdk.network.worker.ListConversation;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.GroupNotifyService;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

/**
 * @author Zaider
 */
public class GroupInfo extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        // CHAT_GROUP_INFO | DATA={"r":0,
        // "members":[{"fullnameAscii":"BomChat","avatar90":"http://s0.bomchat.com/avatar/2014/07/16/1405491166321_ios_file0.jpg","sex":2,"online":0,"fullname":"BomChat","lastVisitDate":1422007687,"userId":1},{"fullnameAscii":"Dau Ngoc Huy","avatar90":"http://s0.bomchat.com/avatar/2014/12/16/1418749096370_ios_file0.jpg","sex":2,"online":1,"fullname":"Đậu Ngọc Huy","lastVisitDate":1422091783,"userId":3},{"phoneNumber":"84984081408","fullnameAscii":"Enca","avatar90":"","sex":1,"online":0,"fullname":"Enca","lastVisitDate":1422007626,"userId":1020}]
        // ,"name":"nhom chat 1","admin":1020,"group":3}
        //GROUP_INFO_2 => them truong done
        packet.decodeJson();

        try {
            int r = packet.optFieldInt("r", 0);
            if (r > 1)
                return;
            if (r == 1) {
                int groupId = packet.getFieldInt("group");
                ListConversation.mapPacketConversation.remove(groupId + "_" + Constant.CHAT_TYPE_GROUP);
                Queue<Packet> queue = WaitForUserInfoPacket.getGroup(groupId);
                if (queue != null) {
                    while (!queue.isEmpty()) {
                        Packet p1 = queue.remove();
                        p1.setField("list", new JSONArray());
                        ConnectionManager.slaveClient.getHandler().havePacket(p1, ConnectionManager.slaveClient);
                    }
                    // remove
                    WaitForUserInfoPacket.removeGroup(groupId);
                }
                return;
            }
            JSONArray jsonMember = (JSONArray) packet.getField("members");
            String groupName = packet.optFieldString("name", "");
            String tag = packet.optFieldString("tag", "");
            int adminId = packet.optFieldInt("admin", 0);
            int groupId = packet.optFieldInt("group", 0);
            int type = packet.optFieldInt("type", 0);

            Group groupDb = Common.userDb.getGroupByGroupId(groupId);
            //luu lai map member cu
            Map<Integer, Integer> mapMembers = new HashMap<>();
            if (packet.getService() == ServiceType.GROUP_INFO_2.getValue()) {
                if (groupDb != null && groupDb.getStringUsers() != null) {
                    try {
                        JSONArray arrMember = new JSONArray(groupDb.getStringUsers());
                        for (int i = 0; i < arrMember.length(); i++) {
                            int userId = arrMember.getInt(i);
                            mapMembers.put(Integer.valueOf(userId), userId);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            int memberOfGroup = Group.IS_LEAVE;
            if (jsonMember != null) {
                List<String> arrayChatSdkUserId = new ArrayList<>();
                for (int i = 0; i < jsonMember.length(); i++) {
                    JSONObject obMember = jsonMember.getJSONObject(i);
                    int userId = obMember.optInt("userId");
                    String chatSdkUserId = obMember.optString("username", "");
                    String fullname = obMember.optString("fullname", "");
                    String avatar = obMember.optString("avatar90", "");
                    long lastVisitDate = obMember.optLong("lastVisitDate") * 1000L;
                    int status = obMember.optInt("online");
                    int sex = obMember.optInt("sex");

                    // check xem userId nay co chua
                    AzContact contact = Common.userDb.getContactByUserId(userId);
                    if (contact == null || contact.getChatSdkUserId() == null) {//can get name, avatar tu app3
                        contact = new AzContact();
                        contact.setUserId(userId);
                        contact.setChatSdkUserId(chatSdkUserId);
                        contact.setName(fullname);
                        contact.setAvatar(avatar);
                        contact.setStatus(status);
                        contact.setSex(sex);
                        contact.setLastVisitDate(lastVisitDate);
                        Common.userDb.insertContact(contact);
                        UserManager.getInstance().addContactNeedGetInfo(contact);
                        arrayChatSdkUserId.add(chatSdkUserId);
                    } else {
                        contact.setStatus(status);
                        if (tag != null && tag.equals("azcare-live-support-group"))
                            contact.setName(fullname);
                        contact.setSex(sex);
                        contact.setLastVisitDate(lastVisitDate);
                        Common.userDb.updateContact(contact);
                    }
                    UserManager.getInstance().addContact(contact);
                    if (!mapMembers.containsKey(Integer.valueOf(userId))) {
                        mapMembers.put(Integer.valueOf(userId), userId);
                    }
                }

                if (arrayChatSdkUserId.size() > 0 && ChatSdkClient.getInstance().getUserListener() != null) {
                    int purpose = Constant.GET_USER_INFO_FOR_GROUP + groupId;
                    if (WaitForUserInfoPacket.getQueueId(purpose) == null) {
                        WaitForUserInfoPacket.putQueueId(purpose, packet);
                        ChatSdkClient.getInstance().getUserListener().getUserInfo(arrayChatSdkUserId, purpose);
                    }
                    return;
                }
            }

            JSONArray jsonArray = new JSONArray();
            for (Map.Entry<Integer, Integer> entry : mapMembers.entrySet()) {
                int userId = entry.getValue();
                jsonArray.put(userId);
                if (userId == Common.userId)
                    memberOfGroup = Group.IS_MEMBER;
            }
//            if (packet.optFieldInt("done", 0) == 0)
//                return;
            Group group = new Group(groupId, groupName, adminId, null, jsonArray.toString(), memberOfGroup);
            group.setTag(tag);
            group.setPublicChat(type);
            group.setIsGetGroupInfo(Group.IS_GETTED);
            group.setCount(mapMembers.size());
            if (groupDb != null) {
                if (groupName == null || groupName.length() == 0)
                    group.setGroupName(groupDb.getGroupName());
                if (group.getGroupName() == null || group.getGroupName().length() == 0)
                    group.setGroupName(Common.context.getString(R.string.chatsdk_no_name));
                Common.userDb.updateGroup(group);
            } else {
                if (group.getGroupName() == null || group.getGroupName().length() == 0)
                    group.setGroupName(Common.context.getString(R.string.chatsdk_no_name));
                Common.userDb.insertGroup(group);
            }

            if (packet.optFieldInt("done", 0) == 1) {
                // kiem tra xem co packet nao dang cho` dc xu ly voi group nay ko
                Queue<Packet> queue = WaitForUserInfoPacket.getGroup(groupId);
                if (queue != null) {
                    while (!queue.isEmpty()) {
                        Packet p1 = queue.remove();
                        Log.i("TAG", "GroupInfo: Day lai du lieu getGroupIdOfSupport=" + groupId);
                        ConnectionManager.slaveClient.getHandler().havePacket(p1, ConnectionManager.slaveClient);
                    }
                    // remove
                    WaitForUserInfoPacket.removeGroup(groupId);
                }

                GroupNotifyService.notifyGroupInfo(groupId);
                //kiem tra xe co packet nao o message queue khong
                WaitForUserInfoPacket.removeAndSendQueueMessage("group_" + groupId, Constant.CHAT_TYPE_GROUP);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
