package com.chatsdk.network.worker;


import com.chatsdk.common.Common;
import com.chatsdk.network.packet.Packet;

import org.json.JSONException;

import java.util.List;

/**
 * DELETE_CLOUD_MESSAGE | DATA={"r":0,"msgId":1450957212,"senderId":34547,"type":1,"chatId":34547,"modified":1451358443976}
 */
public class DeleteCloudMessage extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            int r = packet.getFieldInt("r");
            //xoa packet trong pref
            List<Packet> packets = Common.messageDb.getListPacket();
            for (Packet packet1 : packets) {
                if (packet.getService() == packet1.getService()) {
                    int msgId = packet.getFieldInt("msgId");
                    int chatId = packet.getFieldInt("chatId");
                    int msgId1 = packet1.getFieldInt("msgId");
                    int chatId1 = packet1.getFieldInt("chatId");
                    if (msgId == msgId1 && chatId == chatId1) {
                        Common.messageDb.deletePacket(packet1.getId());
                        return;
                    }
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
