package com.chatsdk.network.worker.webrtc;

import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.webrtc.libcall.PeerConnectionManager;

import org.json.JSONObject;

/**
 * Created by ChatSDK on 4/5/2016.
 * Processor not found﹕ Service=CALLOUT_WEBRTC_INFO | DATA={"data":{"type":"answer","sdp":"v=0\r\no=- 7241438342368275593 2 IN IP4 127.0.0.1\r\ns=-\r\nt=0 0\r\na=group:BUNDLE audio video\r\na=msid-semantic:WMS *\r\nm=audio 9 RTP/SAVPF 0 8\r\nc=IN IP4 0.0.0.0\r\na=rtcp:9 IN IP4 0.0.0.0\r\na=ice-ufrag:EgNh8FT6UNe3lpqx\r\na=ice-pwd:n9MOCcWEHzcGqE2HKkmBkV4P\r\na=mid:audio\r\na=extmap:1 urn:ietf:params:rtp-hdrext:ssrc-audio-level\r\na=extmap:3 http://www.webrtc.org/experiments/rtp-hdrext/abs-send-time\r\na=sendrecv\r\na=rtcp-mux\r\na=crypto:1 AES_CM_128_HMAC_SHA1_80 inline:xn0P3cwfvDGVFrjqHvO/KXPhQEB12EU6tFvrzr+7\r\na=rtpmap:0 PCMU/8000\r\na=rtpmap:8 PCMA/8000\r\na=maxptime:60\r\n"},"type":1}
 * 04-05 17:51:26.706  20776-20850/com.chatsdk I/onMessageReceived﹕ Service=CALLOUT_WEBRTC_INFO | DATA={"data":{"sdpMLineIndex":0,"candidate":"candidate:3147222863 1 udp 2122260223 192.168.1.58 50008 typ host generation 0 ufrag EgNh8FT6UNe3lpqx","sdpMid":"audio"},"type":2}
 * 04-05 17:51:26.706  20776-20850/com.chatsdk I/Processor not found﹕ Service=CALLOUT_WEBRTC_INFO | DATA={"data":{"sdpMLineIndex":0,"candidate":"candidate:3147222863 1 udp 2122260223 192.168.1.58 50008 typ host generation 0 ufrag EgNh8FT6UNe3lpqx","sdpMid":"audio"},"type":2}
 */
public class WebRTCCallOut extends ProcessorBase {
    @Override
    public void process(Packet packet) {
        try {
            packet.decodeJson();
            int type = packet.getFieldInt("type");
            JSONObject object = (JSONObject) packet.getField("data");
            object.put("callIn", 1);
            if (type == 1) {
                PeerConnectionManager.getInstance().setRemoteDescription(object);
            } else {
                String str = object.getString("candidate");
                object.put("sdp", str);
                object.remove("candidate");
                PeerConnectionManager.getInstance().addIceCandidate(object);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
