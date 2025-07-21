package com.chatsdk.network.worker;


import com.chatsdk.common.Common;
import com.chatsdk.network.packet.Packet;

import org.json.JSONException;

import java.util.List;

/**
 * DELETE_CLOUD_CONVERSATION | DATA={"r":0,"type":1,"lastTimeCreated":1451030946550,"chatId":35668}
 */
public class DeleteCloudConversation extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            int r = packet.getFieldInt("r");
            //xoa packet trong pref
            List<Packet> packets = Common.messageDb.getListPacket();
            for (Packet packet1 : packets) {
                if (packet.getService() == packet1.getService()) {
                    int type = packet.getFieldInt("type");
                    long lastTimeCreated = (long) packet.getField("lastTimeCreated");
                    int chatId = packet.getFieldInt("chatId");
                    int type1 = packet1.getFieldInt("type");
                    long lastTimeCreated1 = (long) packet1.getField("lastTimeCreated");
                    int chatId1 = packet1.getFieldInt("chatId");
                    if (type == type1 && lastTimeCreated == lastTimeCreated1 && chatId == chatId1) {
                        Common.messageDb.deletePacket(packet1.getId());
                        return;
                    }
                }
            }

            //xoa
            int chatId = packet.getFieldInt("chatId");
            Common.mapGetMessages.remove("1_" + chatId);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
