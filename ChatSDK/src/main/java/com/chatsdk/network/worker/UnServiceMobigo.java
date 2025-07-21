package com.chatsdk.network.worker;

import com.chatsdk.AzStackClient;
import com.chatsdk.network.packet.Packet;

import org.json.JSONException;

/**
 * Created by v2tie on 2017-04-26.
 */

class UnServiceMobigo extends ProcessorBase {
    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            int r = packet.getFieldInt("r");
            if (AzStackClient.getInstance().getAzStackChargingMobiGoListener() != null) {
                AzStackClient.getInstance().getAzStackChargingMobiGoListener().onUnService(r);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
