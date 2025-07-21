package com.chatsdk.activity;

import android.content.Context;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import com.chatsdk.R;
import com.chatsdk.business.SendPacketBusiness;
import com.chatsdk.common.Common;
import com.chatsdk.webrtc.libcall.PeerConnectionManager;
import com.chatsdk.webrtc.libcall.WebRtcCallListener;
import com.chatsdk.webrtc.libcall.WebRtcCallUtil;

import org.json.JSONObject;
import org.webrtc.MediaStream;

/**
 * Created by Computer on 01/24/2018.
 */

public class TestCallInActivity extends AppCompatActivity {

    private Button btnAnswer, btnStop;
    private String mSdp, mCandidate = "";
    private boolean isCalling = false;
    private int callType;
    private String destination, phoneNumber;
    private int callId;
    private int countCan = 0;
    private AudioManager audioManager;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.test_call_in);

        btnAnswer = (Button) findViewById(R.id.answer);
        btnStop = (Button) findViewById(R.id.stop);

        Common.handler = new Handler();
        Common.isWebRTCCalling = true;

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            callId = extras.getInt("callId");
            phoneNumber = extras.getString("phoneNumber");
            destination = extras.getString("destination");
            callType = extras.getInt("callType");
        }

        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        audioManager.requestAudioFocus(new AudioManager.OnAudioFocusChangeListener() {
            @Override
            public void onAudioFocusChange(int i) {
                Log.e("audio", i + "");
            }
        }, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);
        audioManager.setMicrophoneMute(false);
        if (audioManager.isWiredHeadsetOn()) {
            audioManager.setSpeakerphoneOn(false);
        }

        SendPacketBusiness.changeStatusCallIn(callId, phoneNumber, destination, 180, callType, "");

        btnAnswer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                WebRtcCallUtil.startCall(Common.context, new WebRtcCallListener() {
                    @Override
                    public void onIceCandidate(JSONObject candidate) {
                        if (WebRtcCallUtil.webRTCCallInfo.isCallout) {
                            try {
                                String strCandidate = candidate.getString("sdp");
                                candidate.put("candidate", strCandidate);
                                candidate.remove("sdp");

                                String can = candidate.getString("candidate");
                                can = "\r\na=" + can;
                                mCandidate = mCandidate + can;
                                countCan++;
                                Log.e("candidate call-in", mCandidate + "");

                                Common.handler.postDelayed(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (!isCalling && countCan > 0) {
                                            isCalling = true;
                                            SendPacketBusiness.changeStatusCallIn(callId, phoneNumber, destination,
                                                    200, callType, mSdp + mCandidate);
                                            WebRtcCallUtil.webRTCCallInfo.status = 200;
                                        }
                                    }
                                }, 2000);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }

                    @Override
                    public void onSdp(JSONObject sdp) {
                        if (WebRtcCallUtil.webRTCCallInfo.isCallout) {
                            try {
                                mSdp = sdp.getString("sdp");
                                Log.e("sdp call-in", mSdp + "");
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }

                    @Override
                    public void onFirstRTPReceived() {
                    }

                    @Override
                    public void ongAddStream(final MediaStream stream) {
                    }
                }, true, false, null, null, null, true);
//                PeerConnectionManager.getInstance().setRemoteDescription(WebRtcCallUtil.webRTCCallInfo.sdp);
            }
        });

        btnStop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SendPacketBusiness.changeStatusCallIn(callId, phoneNumber, destination, 700, callType, "");
                endCall();
            }
        });
    }

    public void endCall() {
        countCan = 0;
        isCalling = false;
        if (WebRtcCallUtil.webRTCCallInfo != null && WebRtcCallUtil.webRTCCallInfo.callId == callId)
            WebRtcCallUtil.webRTCCallInfo = null;
        if (PeerConnectionManager.getInstance().callStarted)
            WebRtcCallUtil.stopCall();
        Common.isWebRTCCalling = false;
        finish();
    }
}
