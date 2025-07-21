package com.chatsdk.network.worker;

import com.chatsdk.AzStackClient;
import com.chatsdk.network.packet.Packet;

import org.json.JSONException;

/**
 * Created by Dang Luu on 4/3/2017.
 */

class ChargingMobigo extends ProcessorBase {
    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            int r = packet.getFieldInt("r");
            int amount = packet.getFieldInt("amount");
            int action = packet.getFieldInt("action");
            if (AzStackClient.getInstance().getAzStackChargingMobiGoListener() != null) {
                AzStackClient.getInstance().getAzStackChargingMobiGoListener().onChargingCompleted(r, amount, action);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
