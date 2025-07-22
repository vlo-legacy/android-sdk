package com.chatsdk.common;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.exception.ChatSdkException;
import com.chatsdk.network.connect.PacketSenderThread;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Zaider
 */
public class GroupUtils {

    private List<String> chatSdkUserIds;
    public static List<Integer> lstUserIds = new ArrayList<>();
    public static int membersNum;
    public static String groupName;
    public static int groupId;
    public static String tag;

    public void createGroup(String name, List<String> chatSdkUserIds) {
        if (chatSdkUserIds == null || chatSdkUserIds.size() == 0) {
            throw new ChatSdkException("No users selected.");
        }

        lstUserIds.clear();
        membersNum = chatSdkUserIds.size();
        groupName = name;

        JSONArray jsonArray = new JSONArray(chatSdkUserIds);
        Packet packet = new Packet(ServiceType.LIST_USERINFO_BY_USERNAME);
        packet.setField("purpose", Constant.GET_USER_INFO_CREATE_GROUP);
        packet.setField("appId", ChatSdkClient.getAppId());
        packet.setField("usernameList", jsonArray);
        tag = "";
        PacketSenderThread.getInstance().send(packet);
    }


    public void createGroup(String name, List<String> chatSdkUserIds, String tag) {
        if (chatSdkUserIds == null || chatSdkUserIds.size() == 0) {
            throw new ChatSdkException("No users selected.");
        }

        lstUserIds.clear();
        membersNum = chatSdkUserIds.size();
        groupName = name;

        JSONArray jsonArray = new JSONArray(chatSdkUserIds);
        Packet packet = new Packet(ServiceType.LIST_USERINFO_BY_USERNAME);
        packet.setField("purpose", Constant.GET_USER_INFO_CREATE_GROUP);
        packet.setField("appId", ChatSdkClient.getAppId());
        packet.setField("usernameList", jsonArray);
        GroupUtils.tag = tag;
        PacketSenderThread.getInstance().send(packet);
    }

    public void inviteToGroup(int id, List<String> chatSdkUserIds) {
        if (chatSdkUserIds == null || chatSdkUserIds.size() == 0) {
            throw new ChatSdkException("No users selected.");
        }

        lstUserIds.clear();
        membersNum = chatSdkUserIds.size();
        groupId = id;

        JSONArray jsonArray = new JSONArray(chatSdkUserIds);
        Packet packet = new Packet(ServiceType.LIST_USERINFO_BY_USERNAME);
        packet.setField("purpose", Constant.GET_USER_INFO_INVITE_GROUP);
        packet.setField("appId", ChatSdkClient.getAppId());
        packet.setField("usernameList", jsonArray);
        PacketSenderThread.getInstance().send(packet);
    }

}
