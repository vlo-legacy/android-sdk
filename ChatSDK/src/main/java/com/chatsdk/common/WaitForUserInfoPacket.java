package com.chatsdk.common;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.LinkedBlockingQueue;

import org.json.JSONArray;

import android.util.Log;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.business.SendPacketBusiness;
import com.chatsdk.database.model.ObjectMessage;
import com.chatsdk.network.connect.PacketSenderThread;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;

/**
 * @author Zaider
 */
public class WaitForUserInfoPacket {
    private static final Map<String, List<ObjectMessage>> queueMessages = new HashMap<>();
    private static final Map<Integer, Queue<Packet>> queues = new HashMap<>();
    private static final Map<Integer, Queue<Packet>> groupQueues = new HashMap<>();
    private static final Map<Integer, Queue<Packet>> queuesByIds = new HashMap<>();
    private static final List<Integer> userIds = new ArrayList<>();
    private static final List<Packet> packets = new ArrayList<>();

    public static boolean isContainQueueConversation() {
        return userIds.size() > 0;
    }

    public static void clearQueues() {
        queues.clear();
        groupQueues.clear();
        queuesByIds.clear();
        queueMessages.clear();
    }

    public static void addQueueMessage(ObjectMessage message) {
        List<ObjectMessage> messages = queueMessages.get(message.chatSdkUserId);
        if (messages == null) {
            messages = new ArrayList<>();
            messages.add(message);
            queueMessages.put(message.chatSdkUserId, messages);

            //send
            if (message.groupId == 0)
                SendPacketBusiness.getListUserIdByChatSdkUserId(message.chatSdkUserId, Constant.GET_USER_INFO_FOR_SEND_MESSAGE);
            else//lay thong tin group
                SendPacketBusiness.getGroupInfoFromServer(message.groupId);
        } else {
            messages.add(message);
            queueMessages.put(message.chatSdkUserId, messages);
        }
        messages.add(message);
    }

    public static void removeAndSendQueueMessage(String chatSdkUserId, int chatType) {
        List<ObjectMessage> messages = queueMessages.get(chatSdkUserId);
        if (messages != null) {
            for (ObjectMessage objectMessage : messages) {
                Utils.sendObjectMessage(objectMessage, chatType);
            }
        }
    }

    public static void addConversationPacket(int userId, Packet packet) {
        Utils.log("addConversationPacket: userId=" + userId);
        userIds.add(Integer.valueOf(userId));
        packets.add(packet);
    }

    public static void putConversationPacket() {
        List<Integer> userIds2 = new ArrayList<>();
        List<Packet> packets2 = new ArrayList<>();
        JSONArray jsonArray = new JSONArray();
        //tach ra thanh list 50 userid gui 1 lan
        for (int i = 0; i < userIds.size(); i++) {
            Integer userId = userIds.get(i);
            Packet packet = packets.get(i);

            Queue<Packet> queue = queues.get(userId);// queue cac packet dang cho`
            // co UserInfo de xu ly tiep
            // kiem tra lan` dau tien can lay thong tin userId thi gui UserInfo den
            // server
            if (queue == null) {
                queue = new LinkedBlockingQueue<Packet>();
                queues.put(userId, queue);
                queue.add(packet);

                userIds2.add(Integer.valueOf(userId));
                packets2.add(packet);

                jsonArray.put(userId);
                if (jsonArray.length() == 50) {//send
                    Packet packet2 = new Packet(ServiceType.LIST_USERINFO_BY_USERID);
                    packet2.setField("purpose", Constant.GET_USER_INFO_HAVE_MSG);
                    packet2.setField("appId", ChatSdkClient.getAppId());
                    packet2.setField("userIdList", jsonArray);
                    PacketSenderThread.getInstance().send(packet2);
                    Utils.log("WaitForUserInfoPacket putConversationPacket: jsonArray=" + jsonArray.toString());
                    jsonArray = new JSONArray();
                }
            } else {
                queue.add(packet);
            }
        }
        if (jsonArray.length() > 0) {
            Packet packet2 = new Packet(ServiceType.LIST_USERINFO_BY_USERID);
            packet2.setField("purpose", Constant.GET_USER_INFO_HAVE_MSG);
            packet2.setField("appId", ChatSdkClient.getAppId());
            packet2.setField("userIdList", jsonArray);
            PacketSenderThread.getInstance().send(packet2);
            Utils.log("WaitForUserInfoPacket putConversationPacket: jsonArray=" + jsonArray.toString());
        }
        userIds.clear();
        packets.clear();
    }

    public static void put(int userId, Packet packet) {
        packet.setField("waitForInfo", 1);
        Queue<Packet> queue = queues.get(userId);// queue cac packet dang cho`
        // co UserInfo de xu ly tiep

        // kiem tra lan` dau tien can lay thong tin userId thi gui UserInfo den
        // server
        if (queue == null) {
            queue = new LinkedBlockingQueue<Packet>();
            queues.put(userId, queue);
            queue.add(packet);

            // get user info from ChatSDK user id
            Packet packet2 = new Packet(ServiceType.LIST_USERINFO_BY_USERID);
            packet2.setField("purpose", Constant.GET_USER_INFO_HAVE_MSG);
            packet2.setField("appId", ChatSdkClient.getAppId());
            JSONArray jsonArray = new JSONArray();
            jsonArray.put(userId);
            packet2.setField("userIdList", jsonArray);
            PacketSenderThread.getInstance().send(packet2);
            Utils.log("WaitForUserInfoPacket put: jsonArray=" + jsonArray.toString());
        } else {
            queue.add(packet);
        }
    }

    public static void putQueueId(int queueId, Packet packet) {
        Queue<Packet> queue = queuesByIds.get(queueId);// queue cac packet dang cho`
        // co UserInfo de xu ly tiep
        // server
        if (queue == null) {
            queue = new LinkedBlockingQueue<>();
            queuesByIds.put(queueId, queue);
            queue.add(packet);
        } else {
            queue.add(packet);
        }
    }

    public static Queue<Packet> getQueueId(int queueId) {
        return queuesByIds.get(queueId);
    }

    public static void removeQueueId(int queueId) {
        queuesByIds.remove(queueId);
    }

    public static void putGroup(int groupId, Packet packet) {
        packet.setField("waitForInfo", 1);
        Queue<Packet> queue = groupQueues.get(groupId);

        // kiem tra lan` dau tien can lay thong tin userId thi gui UserInfo den
        // server
        if (queue == null) {
            Log.i("TAG", "Add vao queue(chua ton tai): getGroupIdOfSupport=" + groupId);
            queue = new LinkedBlockingQueue<Packet>();
            groupQueues.put(groupId, queue);
            queue.add(packet);

            SendPacketBusiness.getGroupInfoFromServer(groupId);
        } else {
            Log.i("TAG", "Add vao queue(da ton tai): getGroupIdOfSupport=" + groupId);
            queue.add(packet);
        }
    }

    public static Map<Integer, Queue<Packet>> getQueues() {
        return queues;
    }

    public static Queue<Packet> get(int userId) {
        return queues.get(userId);
    }

    public static void remove(int userId) {
        queues.remove(Integer.valueOf(userId));
    }

    public static Map<Integer, Queue<Packet>> getGroupQueues() {
        return groupQueues;
    }

    public static Queue<Packet> getGroup(int groupId) {
        return groupQueues.get(groupId);
    }

    public static void removeGroup(int groupId) {
        groupQueues.remove(Integer.valueOf(groupId));
    }
}
