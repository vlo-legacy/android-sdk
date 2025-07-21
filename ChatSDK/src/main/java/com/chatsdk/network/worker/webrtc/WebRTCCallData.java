package com.chatsdk.network.worker.webrtc;

import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.webrtc.libcall.PeerConnectionManager;
import com.chatsdk.webrtc.libcall.WebRtcCallUtil;

import org.json.JSONObject;

/**
 * Created by tantn on 3/15/2016.
 * {"to": 234, "callId": 2234567,"type":1,"data": {json}, "from": 111}
 */
public class WebRTCCallData extends ProcessorBase {
    @Override
    public void process(Packet packet) {
        try {
            packet.decodeJson();
            JSONObject obData = packet.optFieldJson("data", null);
            int type = packet.getFieldInt("type");
            int callId = packet.getFieldInt("callId");
            obData.put("callIn", 0);
            if (WebRtcCallUtil.webRTCCallInfo != null && WebRtcCallUtil.webRTCCallInfo.callId != callId)
                return;
            if (type == 1) {//sdp
                WebRtcCallUtil.webRTCCallInfo.sdp = obData;
                PeerConnectionManager.getInstance().setRemoteDescription(obData);//{type, sdp}
            } else if (type == 2) {//candidate
                if (PeerConnectionManager.getInstance().callStarted)
                    PeerConnectionManager.getInstance().addIceCandidate(obData);
                else
                    WebRtcCallUtil.webRTCCallInfo.candidateQueues.add(obData);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
