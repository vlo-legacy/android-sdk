package com.chatsdk.network.worker.webrtc;

import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

import org.json.JSONObject;

/**
 * Created by tantn on 3/15/2016.
 */
public class WebRTCCallOutError extends ProcessorBase {
    @Override
    public void process(Packet packet) {
        try {
            packet.decodeJson();
            JSONObject dataOb = (JSONObject) packet.getField("data");
            int callId = dataOb.getInt("callId");
            NotifyService.changeCallWebRTCStatus(callId, -555);//error
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
