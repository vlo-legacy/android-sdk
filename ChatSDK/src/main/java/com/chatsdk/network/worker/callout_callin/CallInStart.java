package com.chatsdk.network.worker.callout_callin;

import android.content.Intent;
import android.util.Log;

import com.chatsdk.activity.CallInWRTCActivity;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.PrefUtils;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.webrtc.libcall.WebRTCCallInfo;
import com.chatsdk.webrtc.libcall.WebRtcCallUtil;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Created by v2tien on 2018-01-21.
 */

public class CallInStart extends ProcessorBase {

//    {"callId":1538019650,
// "sdp_candidate":"v=0\r\no=FreeSWITCH 1537998747 1537998748 IN IP4 42.112.17.183\r\ns=FreeSWITCH\r\n
// c=IN IP4 42.112.17.183\r\nt=0 0\r\na=msid-semantic: WMS C35FpD3mMMIpVQ2Y2SjrDBWhope1ExO6\r\nm=audio
// 20908 RTP\/SAVPF 8 0 101\r\na=rtpmap:8 PCMA\/8000\r\na=rtpmap:0 PCMU\/8000\r\na=rtpmap:101 telephone
// -event\/8000\r\na=fingerprint:sha-256 90:74:96:68:50:79:1B:FD:11:E0:22:51:E1:4B:46:42:65:88:F8:3B:49
// :63:52:5F:C7:2D:2A:1F:2C:26:A3:22\r\na=setup:actpass\r\na=rtcp-mux\r\na=rtcp:20908 IN IP4 42.112.17.
// 183\r\na=ssrc:3954076535 cname:rKBGevTQ8s6U8YJ1\r\na=ssrc:3954076535 msid:C35FpD3mMMIpVQ2Y2SjrDBWhope
// 1ExO6 a0\r\na=ssrc:3954076535 mslabel:C35FpD3mMMIpVQ2Y2SjrDBWhope1ExO6\r\na=ssrc:3954076535 label:C35
// FpD3mMMIpVQ2Y2SjrDBWhope1ExO6a0\r\na=ice-ufrag:GSiak5iykmpOK4K1\r\na=ice-pwd:EcyIxhpvzmgxbPpIxxIIsQ6C\
// r\na=candidate:1184426566 1 udp 659136 42.112.17.183 20908 typ host generation 0\r\na=candidate:118442
// 6566 2 udp 659136 42.112.17.183 20908 typ host generation 0\r\na=ptime:20\r\n",
// "from":"0353458729",
// "to":"0879001031",
// "turn_server":[{"password":"hieutrinh","url":"stun:nat3.chatsdk.com:3478","username":"hieutrinh"},
// {"password":"hieutrinh","url":"turn:nat3.chatsdk.com:3478?transport=udp","username":"hieutrinh"},
// {"password":"hieutrinh","url":"turn:nat3.chatsdk.com:3478?transport=tcp","username":"hieutrinh"}],
// "callType":2}

    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            Log.e("call-in-start", packet.getJsonData() + "");
            String obIceServer = packet.optFieldString("turn_server", null);
            PrefUtils.putString(Constant.PREF_ICE_SERVER, obIceServer);
            int callId = packet.getFieldInt("callId");
            String from = packet.optFieldString("from", "");// destination
            String to = packet.optFieldString("to", ""); // phone number
            int callType = packet.getFieldInt("callType");

            String sdp_candidate = packet.getFieldString("sdp_candidate");
//            PrefUtils.putString(Constant.SDP_CANDIDATE, sdp_candidate);

            WebRtcCallUtil.webRTCCallInfo = new WebRTCCallInfo();
            WebRtcCallUtil.webRTCCallInfo.callId = callId;
            WebRtcCallUtil.webRTCCallInfo.status = 0;//start
            WebRtcCallUtil.webRTCCallInfo.timeStartAnswer = 0;
            WebRtcCallUtil.webRTCCallInfo.isCallin = true;

            JSONObject obData = new JSONObject();
            obData.put("type", "offer");
            obData.put("sdp", sdp_candidate);
            obData.put("callIn", 2);
            WebRtcCallUtil.webRTCCallInfo.sdp = obData;

            Intent intent = new Intent(Common.context, CallInWRTCActivity.class);
            intent.putExtra("callId", callId);
            intent.putExtra("destination", from);
            intent.putExtra("phoneNumber", to);
            intent.putExtra("callType", callType);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            Common.context.startActivity(intent);

            Common.isWebRTCCalling = true;
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
