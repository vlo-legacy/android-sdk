package com.chatsdk.network.worker;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.network.packet.Packet;

import org.json.JSONException;

/**
 * Created by Zaider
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
            if(ChatSdkClient.getInstance().getStackCheckServiceMobiGoListener() != null){
                ChatSdkClient.getInstance().getStackCheckServiceMobiGoListener().onCheckService(r, auto, startTime, endTime);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
