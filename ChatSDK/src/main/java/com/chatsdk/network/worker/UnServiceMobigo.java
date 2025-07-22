package com.chatsdk.network.worker;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.network.packet.Packet;

import org.json.JSONException;

/**
 * Created by Zaider
 */

class UnServiceMobigo extends ProcessorBase {
    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            int r = packet.getFieldInt("r");
            if (ChatSdkClient.getInstance().getChatSdkChargingMobiGoListener() != null) {
                ChatSdkClient.getInstance().getChatSdkChargingMobiGoListener().onUnService(r);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
