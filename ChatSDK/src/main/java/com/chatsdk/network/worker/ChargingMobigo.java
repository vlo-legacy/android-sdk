package com.chatsdk.network.worker;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.network.packet.Packet;

import org.json.JSONException;

/**
 * Created by Zaider
 */

class ChargingMobigo extends ProcessorBase {
    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            int r = packet.getFieldInt("r");
            int amount = packet.getFieldInt("amount");
            int action = packet.getFieldInt("action");
            if (ChatSdkClient.getInstance().getChatSdkChargingMobiGoListener() != null) {
                ChatSdkClient.getInstance().getChatSdkChargingMobiGoListener().onChargingCompleted(r, amount, action);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
