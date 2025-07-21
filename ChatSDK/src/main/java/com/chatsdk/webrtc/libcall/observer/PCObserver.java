package com.chatsdk.webrtc.libcall.observer;

import android.util.Log;

import com.chatsdk.service.NotifyService;
import com.chatsdk.webrtc.libcall.WebRtcCallListener;
import com.chatsdk.webrtc.libcall.WebRtcCallUtil;

import org.json.JSONException;
import org.json.JSONObject;
import org.webrtc.DataChannel;
import org.webrtc.IceCandidate;
import org.webrtc.MediaStream;
import org.webrtc.PeerConnection;
import org.webrtc.RtpReceiver;

/**
 * Created by daungochuy on 1/25/16.
 */
public class PCObserver implements PeerConnection.Observer {
    private WebRtcCallListener webRtcCallListener;

    public PCObserver(WebRtcCallListener webRtcCallListener) {
        this.webRtcCallListener = webRtcCallListener;
    }

    @Override
    public void onSignalingChange(PeerConnection.SignalingState signalingState) {
        Log.e("demo", "+++++++++++++++++++++++ onSignalingChange");
    }

    @Override
    public void onIceConnectionChange(PeerConnection.IceConnectionState iceConnectionState) {
        Log.e("demo", "+++++++++++++++++++++++ onIceConnectionChange");
        if (iceConnectionState == PeerConnection.IceConnectionState.CONNECTED) {
            if (WebRtcCallUtil.webRTCCallInfo != null && !WebRtcCallUtil.webRTCCallInfo.isCallout && !WebRtcCallUtil.webRTCCallInfo.isTimer) {
                NotifyService.changeCallWebRTCStatus(WebRtcCallUtil.webRTCCallInfo.callId, 200, true);
            }
        }
    }

    @Override
    public void onIceConnectionReceivingChange(boolean b) {
        Log.e("demo", "+++++++++++++++++++++++ onIceConnectionReceivingChange");
    }

    @Override
    public void onIceGatheringChange(PeerConnection.IceGatheringState iceGatheringState) {
        Log.e("demo", "+++++++++++++++++++++++ onIceGatheringChange");
    }

    @Override
    public void onIceCandidate(IceCandidate iceCandidate) {
        Log.e("demo", "+++++++++++++++++++++++ onIceCandidate");

        //send cho peer con lai
        try {
            JSONObject candidate = new JSONObject();
            candidate.put("sdpMid", iceCandidate.sdpMid);
            candidate.put("sdpMLineIndex", iceCandidate.sdpMLineIndex);
            candidate.put("sdp", iceCandidate.sdp);

            webRtcCallListener.onIceCandidate(candidate);

//            Packet packet = new Packet(ServiceType.PROXY);
//            packet.setField("candidate", candidate);
//            packet.setField("version", "2016-02-25-13-28");
//            PacketThreadSender.getInstance().send(packet);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onIceCandidatesRemoved(IceCandidate[] iceCandidates) {

    }

    @Override
    public void onAddStream(final MediaStream stream) {
        Log.e("demo", "+++++++++++++++++++++++ onAddStream");
        if (webRtcCallListener != null) {
            webRtcCallListener.ongAddStream(stream);
        }
    }

    @Override
    public void onRemoveStream(MediaStream mediaStream) {
        Log.e("demo", "+++++++++++++++++++++++ onRemoveStream");
    }

    @Override
    public void onDataChannel(DataChannel dataChannel) {
        Log.e("demo", "+++++++++++++++++++++++ onDataChannel");
    }

    @Override
    public void onRenegotiationNeeded() {
        Log.e("demo", "+++++++++++++++++++++++ onRenegotiationNeeded");
    }

    @Override
    public void onAddTrack(RtpReceiver rtpReceiver, MediaStream[] mediaStreams) {

    }


}
