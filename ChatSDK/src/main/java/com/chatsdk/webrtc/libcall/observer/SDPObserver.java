package com.chatsdk.webrtc.libcall.observer;

import android.util.Log;

import com.chatsdk.common.Common;
import com.chatsdk.webrtc.libcall.PeerConnectionManager;
import com.chatsdk.webrtc.libcall.WebRtcCallListener;

import org.json.JSONException;
import org.json.JSONObject;
import org.webrtc.MediaConstraints;
import org.webrtc.SdpObserver;
import org.webrtc.SessionDescription;

/**
 * Created by daungochuy on 1/25/16.
 */
public class SDPObserver implements SdpObserver {

    private boolean isForLocal;//true = local; false = remote
    private WebRtcCallListener webRtcCallListener;
    private int isCallIn;

    public SDPObserver(boolean isForLocal, WebRtcCallListener webRtcCallListener, int isCallIn) {
        this.isForLocal = isForLocal;
        this.webRtcCallListener = webRtcCallListener;
        this.isCallIn = isCallIn;
    }

    public SDPObserver(boolean isForLocal, WebRtcCallListener webRtcCallListener) {
        this.isForLocal = isForLocal;
        this.webRtcCallListener = webRtcCallListener;
    }

    @Override
    public void onCreateSuccess(final SessionDescription sessionDescription) {
        Log.e("demo", "++++++++++++++++++++ SDPObserver onCreateSuccess \n" + sessionDescription);
        PeerConnectionManager.getInstance().setLocalDescription(sessionDescription);
        Common.handler.post(new Runnable() {
            @Override
            public void run() {
                if (PeerConnectionManager.getInstance().peerConnection != null) {
                    PeerConnectionManager.getInstance().peerConnection.setLocalDescription(new SDPObserver(true, webRtcCallListener), sessionDescription);
                }
            }
        });
    }

    @Override
    public void onCreateFailure(String s) {
        Log.e("demo", "+++++++++++++++++++++++ SDPObserver onCreateFailure");
    }

    @Override
    public void onSetSuccess() {
        Log.e("demo", "+++++++++++++++++++++++ SDPObserver onSetSuccess");

        SessionDescription localDescription = PeerConnectionManager.getInstance().getLocalDescription();
        if (localDescription != null && !PeerConnectionManager.getInstance().isSdpSent()) {
            Log.e("demo", "+++++++++++++++++++++++ gui sdp di");
            try {
                JSONObject jsonSdp = new JSONObject();
                if (localDescription.type == SessionDescription.Type.OFFER) {
                    jsonSdp.put("type", "offer");
                } else if (localDescription.type == SessionDescription.Type.ANSWER) {
                    jsonSdp.put("type", "answer");
                }
                jsonSdp.put("sdp", localDescription.description);
                webRtcCallListener.onSdp(jsonSdp);
                PeerConnectionManager.getInstance().setSdpSent(true);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }

        if (!isForLocal) {
            //create answer
            Log.e("demo", "+++++++++++++++++++++++ create answer");
            // Create SDP constraints.
            final MediaConstraints sdpMediaConstraints = new MediaConstraints();
            sdpMediaConstraints.mandatory.add(new MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"));
            if (PeerConnectionManager.getInstance().isHasVideo()) {
                sdpMediaConstraints.mandatory.add(new MediaConstraints.KeyValuePair("OfferToReceiveVideo", "true"));
            } else {
                sdpMediaConstraints.mandatory.add(new MediaConstraints.KeyValuePair("OfferToReceiveVideo", "false"));
            }
            //create thanh cong thi ham: onCreateSuccess trong SDPObserver se duoc goi

            Common.handler.post(new Runnable() {
                @Override
                public void run() {
                    if (PeerConnectionManager.getInstance().peerConnection != null) {
                        PeerConnectionManager.getInstance().peerConnection.createAnswer(new SDPObserver(isForLocal, webRtcCallListener), sdpMediaConstraints);
                    }
                }
            });
        }
    }

    @Override
    public void onSetFailure(String s) {
        Log.e("demo", "+++++++++++++++++++++++ SDPObserver onSetFailure \n" + s);
    }
}
