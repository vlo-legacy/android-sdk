package com.chatsdk.common;

import com.chatsdk.AzStackClient;
import com.chatsdk.exception.AzStackException;
import com.chatsdk.network.connect.PacketSenderThread;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by luannguyen on 12/9/2015.
 */
public class GroupUtils {

    private List<String> azStackUserIds;
    public static List<Integer> lstUserIds = new ArrayList<>();
    public static int membersNum;
    public static String groupName;
    public static int groupId;
    public static String tag;

    public void createGroup(String name, List<String> azStackUserIds) {
        if (azStackUserIds == null || azStackUserIds.size() == 0) {
            throw new AzStackException("No users selected.");
        }

        lstUserIds.clear();
        membersNum = azStackUserIds.size();
        groupName = name;

        JSONArray jsonArray = new JSONArray(azStackUserIds);
        Packet packet = new Packet(ServiceType.LIST_USERINFO_BY_USERNAME);
        packet.setField("purpose", Constant.GET_USER_INFO_CREATE_GROUP);
        packet.setField("appId", AzStackClient.getAppId());
        packet.setField("usernameList", jsonArray);
        tag = "";
        PacketSenderThread.getInstance().send(packet);
    }


    public void createGroup(String name, List<String> azStackUserIds, String tag) {
        if (azStackUserIds == null || azStackUserIds.size() == 0) {
            throw new AzStackException("No users selected.");
        }

        lstUserIds.clear();
        membersNum = azStackUserIds.size();
        groupName = name;

        JSONArray jsonArray = new JSONArray(azStackUserIds);
        Packet packet = new Packet(ServiceType.LIST_USERINFO_BY_USERNAME);
        packet.setField("purpose", Constant.GET_USER_INFO_CREATE_GROUP);
        packet.setField("appId", AzStackClient.getAppId());
        packet.setField("usernameList", jsonArray);
        GroupUtils.tag = tag;
        PacketSenderThread.getInstance().send(packet);
    }

    public void inviteToGroup(int id, List<String> azStackUserIds) {
        if (azStackUserIds == null || azStackUserIds.size() == 0) {
            throw new AzStackException("No users selected.");
        }

        lstUserIds.clear();
        membersNum = azStackUserIds.size();
        groupId = id;

        JSONArray jsonArray = new JSONArray(azStackUserIds);
        Packet packet = new Packet(ServiceType.LIST_USERINFO_BY_USERNAME);
        packet.setField("purpose", Constant.GET_USER_INFO_INVITE_GROUP);
        packet.setField("appId", AzStackClient.getAppId());
        packet.setField("usernameList", jsonArray);
        PacketSenderThread.getInstance().send(packet);
    }

}
