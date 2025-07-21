package com.chatsdk.webrtc.libcall;

import android.util.Log;

import com.chatsdk.common.Common;
import com.chatsdk.webrtc.libcall.observer.SDPObserver;

import org.json.JSONException;
import org.json.JSONObject;
import org.webrtc.IceCandidate;
import org.webrtc.PeerConnection;
import org.webrtc.PeerConnectionFactory;
import org.webrtc.SessionDescription;

/**
 * Created by daungochuy on 1/26/16.
 */
public class PeerConnectionManager {
    private static PeerConnectionManager ourInstance = new PeerConnectionManager();

    public static PeerConnectionManager getInstance() {
        return ourInstance;
    }

    public PeerConnectionFactory peerConnectionFactory;
    public PeerConnection peerConnection;
    public boolean callStarted = false;
    private SessionDescription localDescription;
    private boolean sdpSent;
    private boolean hasVideo;

    private PeerConnectionManager() {
    }

    /**
     * @param sdp JSON: {type, sdp}
     */
    public void setRemoteDescription(JSONObject sdp) {
        try {
            String type1 = sdp.getString("type");
            String sdp1 = sdp.getString("sdp");
            final int isCallIn = sdp.optInt("callIn", 0);
            Log.e("AZStack", "+++++++++++++++++++++sdp= " + sdp1);
            Log.e("AZStack", "+++++++++++++++++++++sdp type= " + type1);
            //
            SessionDescription.Type type = SessionDescription.Type.OFFER;
            if (type1.equals("offer")) {
                type = SessionDescription.Type.OFFER;
            } else if (type1.equals("answer")) {
                type = SessionDescription.Type.ANSWER;
            }
            final SessionDescription sessionDescription = new SessionDescription(type, sdp1);
            final WebRtcCallListener listener = new MyWebRtcCallListener();
            Common.handler.post(new Runnable() {
                @Override
                public void run() {
                    if (PeerConnectionManager.getInstance().peerConnection != null) {
                        PeerConnectionManager.getInstance().peerConnection.setRemoteDescription(new SDPObserver(false, listener, isCallIn), sessionDescription);
                    }
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setRemoteDescription(JSONObject sdp, final WebRtcCallListener listener) {
        try {
            String type1 = sdp.getString("type");
            String sdp1 = sdp.getString("sdp");
            final int isCallIn = sdp.optInt("callIn", 0);
            Log.e("AZStack", "+++++++++++++++++++++sdp= " + sdp1);
            Log.e("AZStack", "+++++++++++++++++++++sdp type= " + type1);
            //
            SessionDescription.Type type = SessionDescription.Type.OFFER;
            if (type1.equals("offer")) {
                type = SessionDescription.Type.OFFER;
            } else if (type1.equals("answer")) {
                type = SessionDescription.Type.ANSWER;
            }
            final SessionDescription sessionDescription = new SessionDescription(type, sdp1);
            Common.handler.post(new Runnable() {
                @Override
                public void run() {
                    if (PeerConnectionManager.getInstance().peerConnection != null) {
                        PeerConnectionManager.getInstance().peerConnection.setRemoteDescription(new SDPObserver(false, listener, isCallIn), sessionDescription);
                    }
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @param candidate JSON: {sdpMid, sdpMLineIndex, sdp}
     */
    public void addIceCandidate(JSONObject candidate) {
        try {
            final String sdpMid = candidate.getString("sdpMid");
            final int sdpMLineIndex = candidate.getInt("sdpMLineIndex");
            final String sdp2 = candidate.getString("sdp");
            Common.handler.post(new Runnable() {
                @Override
                public void run() {
                    PeerConnectionManager.getInstance().peerConnection.addIceCandidate(new IceCandidate(sdpMid, sdpMLineIndex, sdp2));
                }
            });
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public SessionDescription getLocalDescription() {
        return localDescription;
    }

    public void setLocalDescription(SessionDescription localDescription) {
        this.localDescription = localDescription;
    }

    public boolean isSdpSent() {
        return sdpSent;
    }

    public void setSdpSent(boolean sdpSent) {
        this.sdpSent = sdpSent;
    }

    public boolean isHasVideo() {
        return hasVideo;
    }

    public void setHasVideo(boolean hasVideo) {
        this.hasVideo = hasVideo;
    }
}
