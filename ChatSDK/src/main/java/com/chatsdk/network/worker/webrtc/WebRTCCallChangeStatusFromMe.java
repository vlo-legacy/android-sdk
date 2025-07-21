package com.chatsdk.network.worker.webrtc;

import com.chatsdk.common.Common;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

/**
 * CALL_STATUS_CHANGE |
 * DATA={"status":100,"relayServerPort":"","relayServer"
 * :"","rbt":1,"codec"
 * :"pcmu","rel":"INVITE","from":"84986776707","callId":39} //truong hop
 * callout thi relayport vs relayserver null
 */
public class WebRTCCallChangeStatusFromMe extends ProcessorBase {
    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            int callId = packet.getFieldInt("callId");
            //ngat luon cuoc goi

            NotifyService.changeCallWebRTCStatus(callId, 701);
            Common.isWebRTCCalling = false;
        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}
