package com.chatsdk.network.worker.webrtc;

import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;
import com.chatsdk.webrtc.libcall.PeerConnectionManager;
import com.chatsdk.webrtc.libcall.WebRtcCallUtil;

import org.json.JSONObject;

/**
 * Created by tantn on 3/15/2016.
 * WEBRTC_CALL_STATUS_CHANGE | DATA={"callId":123,"reason":0,"from":36206,"to":36204,"status":180}  //to: option
 * trong do:
 * status: //180=do chuong || 200==nghe may || 600=dang ban may || 603=tu choi || 700=ngat cuoc goi (Bye)
 */
public class WebRTCCallStatusChange extends ProcessorBase {
    @Override
    public void process(Packet packet) {
        try {
            packet.decodeJson();
            int status = packet.getFieldInt("status");
            int callId = packet.getFieldInt("callId");
            if (WebRtcCallUtil.webRTCCallInfo != null && WebRtcCallUtil.webRTCCallInfo.callId != callId)
                return;
            if (status == 200) {
                for (JSONObject obData : WebRtcCallUtil.webRTCCallInfo.candidateQueues) {
                    PeerConnectionManager.getInstance().addIceCandidate(obData);
                }
                WebRtcCallUtil.webRTCCallInfo.candidateQueues.clear();
            }
            if (WebRtcCallUtil.webRTCCallInfo != null && (status == 603 || status == 700 || status == 701 || status == 703)) {
                //check end call truoc khi start man hinh call
                WebRtcCallUtil.webRTCCallInfo.isEndCall = status;
            }

            NotifyService.changeCallWebRTCStatus(callId, status);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
