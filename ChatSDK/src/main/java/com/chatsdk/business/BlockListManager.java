package com.chatsdk.business;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.json.JSONArray;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Utils;
import com.chatsdk.network.connect.PacketSenderThread;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;

/**
 * @author Zaider
 */
public class BlockListManager {

    private BlockListManager() {
    }

    public static BlockListManager getInstance() {
        return BlockListManagerHolder.INSTANCE;
    }

    private static class BlockListManagerHolder {
        private static final BlockListManager INSTANCE = new BlockListManager();
    }

    private Map<Integer, String> blocks = new HashMap<Integer, String>();

    public void addBlock(int userId, String chatSdkUserId) {
        blocks.put(userId, chatSdkUserId);
    }

    public String getBlock(int userId) {
        return blocks.get(Integer.valueOf(userId));
    }

    @SuppressWarnings("rawtypes")
    public void checkGetListBlockComplete() {
        List<String> chatSdkUserIds = new ArrayList<String>();
        List<Integer> useIds = new ArrayList<Integer>();
        Iterator it = blocks.entrySet().iterator();
        while (it.hasNext()) {
            Entry entry = (Entry) it.next();
            if (entry.getValue() == null) {
                useIds.add((Integer) entry.getKey());
            } else {
                chatSdkUserIds.add((String) entry.getValue());
            }
        }

        if (useIds.size() > 0) {
            // get list userinfo by userid
            Packet packet = new Packet(ServiceType.LIST_USERINFO_BY_USERID);
            packet.setField("purpose", Constant.GET_USER_INFO_BLOCK_LIST);
            packet.setField("appId", ChatSdkClient.getAppId());
            JSONArray jsonArray = new JSONArray();
            for (Integer userId : useIds) {
                jsonArray.put(userId);
            }
            packet.setField("userIdList", jsonArray);
            PacketSenderThread.getInstance().send(packet);
            Utils.log("BlockListManager checkGetListBlockComplete: jsonArray=" + jsonArray.toString());
        } else {
            blocks.clear();
            if (ChatSdkClient.getInstance().chatSdkBlockListListener != null) {
                ChatSdkClient.getInstance().chatSdkBlockListListener.onListBlockReceiver(chatSdkUserIds);
            }
        }
    }
}
