package com.chatsdk.webrtc.libcall;

import com.chatsdk.business.SendPacketBusiness;
import com.chatsdk.common.Common;

import org.json.JSONObject;
import org.webrtc.MediaStream;

/**
 * Created by tantn on 3/15/2016.
 */
public class MyWebRtcCallListener implements WebRtcCallListener {

    @Override
    public void onIceCandidate(JSONObject candidate) {
        if (WebRtcCallUtil.webRTCCallInfo != null) {
            if (WebRtcCallUtil.webRTCCallInfo.isCallout) {
                try {
                    String strCandidate = candidate.getString("sdp");
                    candidate.put("candidate", strCandidate);
                    candidate.remove("sdp");
                    SendPacketBusiness.webRTCCallOutDataCandidate(candidate);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                SendPacketBusiness.webRTCCallData(WebRtcCallUtil.webRTCCallInfo.userId, WebRtcCallUtil.webRTCCallInfo.callId, 2, candidate);
            }
        }
    }

    @Override
    public void onSdp(JSONObject sdp) {
        if (WebRtcCallUtil.webRTCCallInfo != null) {
            if (WebRtcCallUtil.webRTCCallInfo.isCallout) {
                SendPacketBusiness.webRTCCallOutDataSdp(sdp);
            } else {
                if (WebRtcCallUtil.webRTCCallInfo.from == Common.userId)//thang from gui
                    SendPacketBusiness.webRTCCallInvite(WebRtcCallUtil.webRTCCallInfo.userId, WebRtcCallUtil.webRTCCallInfo.callId, sdp, false);
                else//thang nhan gui
                    SendPacketBusiness.webRTCCallData(WebRtcCallUtil.webRTCCallInfo.userId, WebRtcCallUtil.webRTCCallInfo.callId, 1, sdp);
            }
        }
    }

    @Override
    public void onFirstRTPReceived() {
        //start calling
//        if (WebRtcCallUtil.webRTCCallInfo != null) {
//            NotifyService.changeCallWebRTCStatus(WebRtcCallUtil.webRTCCallInfo.callId, 200, true);
//        }
    }

    @Override
    public void ongAddStream(MediaStream stream) {

    }
}