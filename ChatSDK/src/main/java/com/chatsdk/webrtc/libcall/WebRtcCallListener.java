package com.chatsdk.webrtc.libcall;

import org.json.JSONObject;
import org.webrtc.MediaStream;

/**
 * Created by daungochuy on 3/15/16.
 */
public interface WebRtcCallListener {
    public void onIceCandidate(JSONObject candidate);//{sdpMid, sdpMLineIndex, sdp}

    public void onSdp(JSONObject sdp);//{sdp, type}

    public void onFirstRTPReceived();

    public void ongAddStream(MediaStream stream);
}
