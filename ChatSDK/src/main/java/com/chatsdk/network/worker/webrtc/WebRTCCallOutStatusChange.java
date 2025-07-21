package com.chatsdk.network.worker.webrtc;

import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

import org.json.JSONObject;

/**
 * Created by tantn on 3/15/2016.
 * CALLOUT_WEBRTC_STATUS_CHANGE(409),
 * {"data":{"callId":110306612,"status":180},"to":36021}
 * {"data":{"callId":110306612,"status":180},"to":36021}
 * {"data":{"callId":110306612,"status":180},"to":36021}
 * {"data":{"callId":110306612,"status":180},"to":36021}
 * {"data":{"callId":110306612,"status":200},"to":36021}
 */
public class WebRTCCallOutStatusChange extends ProcessorBase {
    @Override
    public void process(Packet packet) {
        try {
            packet.decodeJson();
            JSONObject dataObject = (JSONObject) packet.getField("data");
            int status = dataObject.getInt("status");
            int callId = dataObject.getInt("callId");

            NotifyService.changeCallWebRTCStatus(callId, status);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
