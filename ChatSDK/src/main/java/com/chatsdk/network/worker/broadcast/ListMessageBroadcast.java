package com.chatsdk.network.worker.broadcast;


import com.chatsdk.R;
import com.chatsdk.common.Constant;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ListMessage;
import com.chatsdk.network.worker.ProcessorBase;

/**
 * tantn
 * //CHAT_BROADCAST_GET_MESSAGES  |
 * DATA={"broadcastId":1007,"lastUpdate":0,"list":[{"serviceType":155,"senderId":36502,"deleted":0,"created":1462776903634,"msgId":1462776905,"modified":1462776903634,"status":1}],"done":1}
 */
public class ListMessageBroadcast extends ProcessorBase {
    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        packet.setField("type", 3);//broadcast

        try {
            int broadcastId = packet.getFieldInt("broadcastId");
            packet.setField("chatId", broadcastId);
        } catch (Exception e) {
            e.printStackTrace();
        }
        ListMessage.handlerPacketMessage(packet, Constant.MESSAGE_READ);
    }
}
