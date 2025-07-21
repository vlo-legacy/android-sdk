package com.chatsdk.network.worker;

import com.chatsdk.AzStackClient;
import com.chatsdk.network.packet.Packet;

import org.json.JSONException;

/**
 * Created by v2tie on 2017-04-26.
 */

class CheckServiceMobigo extends ProcessorBase {
    @Override
    public void process(Packet packet) {
        packet.decodeJson();

        try {
            int r = packet.getFieldInt("r");
            int auto = packet.getFieldInt("auto");
            String startTime = packet.getFieldString("startTime");
            String endTime = packet.getFieldString("endTime");
            if(AzStackClient.getInstance().getStackCheckServiceMobiGoListener() != null){
                AzStackClient.getInstance().getStackCheckServiceMobiGoListener().onCheckService(r, auto, startTime, endTime);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
