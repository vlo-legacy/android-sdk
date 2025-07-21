package com.chatsdk.network.worker.callout_callin;

import android.util.Log;

import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;
import com.chatsdk.webrtc.libcall.PeerConnectionManager;
import com.chatsdk.webrtc.libcall.WebRtcCallUtil;

import org.json.JSONObject;

/**
 * Created by v2tien on 2018-01-14.
 */

public class CallOutState extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            Log.e("data state", packet.getJsonData() + "");
            int code = packet.getFieldInt("code");
            int callId = packet.getFieldInt("callId");
            if (WebRtcCallUtil.webRTCCallInfo != null && WebRtcCallUtil.webRTCCallInfo.callId != callId)
                return;
            if (code == 200) {
                JSONObject obData = new JSONObject();
                String sdp_candidate = packet.getFieldString("sdp_candidate");
                obData.put("type", "answer");
                obData.put("sdp", sdp_candidate);
                obData.put("callIn", 1);

                WebRtcCallUtil.webRTCCallInfo.sdp = obData;
                PeerConnectionManager.getInstance().setRemoteDescription(obData);//{type, sdp}
            }
            NotifyService.changeCallWebRTCStatus(callId, code);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
